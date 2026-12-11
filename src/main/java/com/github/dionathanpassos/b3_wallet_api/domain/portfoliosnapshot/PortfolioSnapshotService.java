package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import com.github.dionathanpassos.b3_wallet_api.domain.account.AccountRepository;
import com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot.dto.PositionReconstructionResponseDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.assetquotehistory.AssetQuoteHistory;
import com.github.dionathanpassos.b3_wallet_api.domain.assetquotehistory.AssetQuoteHistoryRepository;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.Transaction;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PortfolioSnapshotService {

    private final PortfolioSnapshotRepository portfolioSnapshotRepository;
    private final PositionReconstructionService positionReconstructionService;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AssetQuoteHistoryRepository assetQuoteHistoryRepository;
    private final PortfolioSnapshotItemRepository snapshotItemRepository;


    private static final ZoneId B3_ZONE = ZoneId.of("America/Sao_Paulo");

    @Scheduled(cron = "0 0 8 1 * *", zone = "America/Sao_Paulo")
    @Transactional
    public void synchronizeSnapshot() {
        List<Account> accounts = accountRepository.findAll();

        for (Account account : accounts) {
            transactionRepository.findFirstByAccountOrderByTransactionDateAsc(account)
                    .ifPresent(firstTransaction -> {
                        LocalDate firstTransactionDate = firstTransaction.getTransactionDate();

                        LocalDate startMonthDate = portfolioSnapshotRepository
                                .findFirstByAccountOrderBySnapshotDateDesc(account)
                                .map(last -> last.getSnapshotDate().plusMonths(1))
                                .orElse(firstTransactionDate);
                        processSnapshots(firstTransactionDate, startMonthDate, account, false);
                    });
            
        }
    }

    @Transactional
    public void recalculateSnapshot(Transaction transaction) {

        LocalDate startMonthDate = transaction.getTransactionDate();
        YearMonth lastCompleteMonth = YearMonth.now(B3_ZONE).minusMonths(1);

        if (YearMonth.from(startMonthDate).isAfter(lastCompleteMonth)) {
            return;
        }

        Account account = transaction.getAccount();
        resetSnapshot(account);

        transactionRepository.findFirstByAccountOrderByTransactionDateAsc(account)
                .ifPresent(
                        firstTransaction -> {
                            processSnapshots(firstTransaction.getTransactionDate(), firstTransaction.getTransactionDate(), account, true);
                        }
                );
    }

    private void processSnapshots(
            LocalDate firstTransactionDate, //primeira transacao cadastrada do account
            LocalDate startMonthDate, // Mes/ano onde iniciara o recalculo do snapshot
            Account account,
            boolean overwriteExisting //true para recalcular e atualizar - false para pular e criar apenas o que esta faltando
    ) {
        YearMonth current = YearMonth.from(startMonthDate);
        YearMonth lastMonthComplete = YearMonth.now(B3_ZONE).minusMonths(1);

        while (!current.isAfter(lastMonthComplete)) {
            LocalDate snapshotDate = current.atEndOfMonth();

            Optional<PortfolioSnapshot> snapshotOpt = portfolioSnapshotRepository
                    .findBySnapshotDateAndAccount(snapshotDate, account);

            if (snapshotOpt.isPresent() && !overwriteExisting) {
                current = current.plusMonths(1);
                continue;
            }

            List<Transaction> transactions = transactionRepository
                    .findAllByAccountAndTransactionDateBetweenOrderByTransactionDateAscIdAsc(
                            account,
                            firstTransactionDate,
                            snapshotDate
                    );

            LocalDate startOfMonth = snapshotDate.withDayOfMonth(1);

            List<PositionReconstructionResponseDTO> positions = positionReconstructionService
                    .reconstructPosition(account, transactions);

            BigDecimal totalInvested = BigDecimal.ZERO;
            BigDecimal totalMarketValue = BigDecimal.ZERO;
            Map<Long, BigDecimal> closingPricesByAssetId = new HashMap<>();

            for (PositionReconstructionResponseDTO position : positions) {
                AssetQuoteHistory assetQuote = assetQuoteHistoryRepository
                        .findFirstByAssetAndQuoteDateBetweenOrderByQuoteDateDesc(
                                position.asset(),
                                startOfMonth,
                                snapshotDate
                        );

                BigDecimal closingPrice = (assetQuote != null) ? assetQuote.getPrice() : position.averagePrice();
                closingPricesByAssetId.put(position.asset().getId(), closingPrice);

                totalInvested = totalInvested.add(position.totalInvested());
                totalMarketValue = totalMarketValue.add(
                        BigDecimal.valueOf(position.quantity()).multiply(closingPrice)
                );
            }

            PortfolioSnapshot snapshot;
            if (snapshotOpt.isPresent()) {
                snapshot = snapshotOpt.get();
                snapshot.update(totalInvested, totalMarketValue);
                snapshot = portfolioSnapshotRepository.save(snapshot);

                snapshotItemRepository.deleteAllBySnapshot(snapshot);
                snapshotItemRepository.flush();
            } else {
                snapshot = PortfolioSnapshot.create(account, snapshotDate, totalInvested, totalMarketValue);
                snapshot = portfolioSnapshotRepository.save(snapshot);
            }

            List<PortfolioSnapshotItem> items = new ArrayList<>();
            for (PositionReconstructionResponseDTO position : positions) {
                BigDecimal closingPrice = closingPricesByAssetId.get(position.asset().getId());
                BigDecimal itemMarketValue = BigDecimal.valueOf(position.quantity()).multiply(closingPrice);

                items.add(PortfolioSnapshotItem.create(
                        snapshot,
                        position.asset(),
                        position.quantity(),
                        position.averagePrice(),
                        closingPrice,
                        position.totalInvested(),
                        itemMarketValue
                ));
            }
            snapshotItemRepository.saveAll(items);

            current = current.plusMonths(1);
        }
    }

    private void resetSnapshot(Account account) {
        List<PortfolioSnapshot> snapshots = portfolioSnapshotRepository.findAllByAccount(account);

        snapshotItemRepository.deleteAllBySnapshotIn(snapshots);
        snapshotItemRepository.flush();
        portfolioSnapshotRepository.deleteAllInBatch(snapshots);

    }

}
