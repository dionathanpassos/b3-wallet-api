package com.github.dionathanpassos.b3_wallet_api.domain.accountasset;

import com.github.dionathanpassos.b3_wallet_api.config.security.AuthenticatedUser;
import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import com.github.dionathanpassos.b3_wallet_api.domain.accountasset.dto.AccountAssetResponseDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.Asset;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.AssetType;
import com.github.dionathanpassos.b3_wallet_api.domain.assetquote.AssetQuote;
import com.github.dionathanpassos.b3_wallet_api.domain.assetquote.AssetQuoteRepository;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.Transaction;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.TransactionType;
import com.github.dionathanpassos.b3_wallet_api.domain.user.User;
import com.github.dionathanpassos.b3_wallet_api.exception.BusinessException;
import com.github.dionathanpassos.b3_wallet_api.exception.ResourceNotFoundException;
import com.github.dionathanpassos.b3_wallet_api.infra.asset.integration.AssetCatalogProvider;
import com.github.dionathanpassos.b3_wallet_api.infra.asset.integration.ExternalAssetQuoteDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.BridgeAware;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PositionService {

    private final AccountAssetRepository accountAssetRepository;
    private final AuthenticatedUser authenticatedUser;
    private final AccountAssetMapper accountAssetMapper;
    private final AssetQuoteRepository assetQuoteRepository;


    @Transactional
    public void processTransaction(Transaction transaction) {

        User user = getCurrentUser();

        if (transaction.getType() == TransactionType.BUYING) {
            processBuy(transaction, user);
        } else if (transaction.getType() == TransactionType.SELLING) {
            processSell(transaction, user);
        }
    }

    private void processBuy(Transaction transaction, User user) {

        AccountAsset position = accountAssetRepository.findByAccountAndAssetAndAccountUserId(
                transaction.getAccount(),
                transaction.getAsset(),
                user.getId()
        ).orElseGet(() ->
                AccountAsset.create(
                        transaction.getAccount(),
                        transaction.getAsset()
                )
        );

        position.applyBuy(
                transaction.getTotalAmount(),
                transaction.getQuantity()
        );
        accountAssetRepository.save(position);

    }

    private void processSell(Transaction transaction, User user) {

        //futuramente precisaremos de um lock pessimista
        AccountAsset position = accountAssetRepository.findByAccountAndAssetAndAccountUserId(
                transaction.getAccount(),
                transaction.getAsset(),
                user.getId()
        ).orElseThrow(() ->
                new BusinessException("Não existe posição deste ativo nesta carteira")
        );

        position.applySell(transaction.getQuantity());
        accountAssetRepository.save(position);
    }

    @Transactional
    public void recalculatePosition(List<Transaction> transactions, Account account, Asset asset, User user) {

        Optional<AccountAsset> existing = accountAssetRepository.findByAccountAndAssetAndAccountUserId(account, asset, user.getId());

        if (transactions.isEmpty()) {
            existing.ifPresent(accountAssetRepository::delete);
            return;
        }

        AccountAsset position = existing.orElseGet(() -> AccountAsset.create(account, asset));
        position.resetPosition();

        for (Transaction transaction : transactions) {
            position.applyPosition(
                    transaction.getType(),
                    transaction.getQuantity(),
                    transaction.getTotalAmount()
            );
        }

        accountAssetRepository.save(position);
    }

    private User getCurrentUser() {
        return authenticatedUser.getAuthenticatedUser();
    }

    public Page<AccountAssetResponseDTO> findAll(
            AssetType type,
            Long accountId,
            Pageable pageable
    ) {
        User user = getCurrentUser();

        Page<AccountAsset> positions = accountAssetRepository.findAllFiltered(user, type, accountId, pageable);

        List<Asset> assets = positions.stream()
                .map(AccountAsset::getAsset)
                .toList();

        List<AssetQuote> assetQuotes = assetQuoteRepository.findAllByAssetIn(assets);

        Map<Object, BigDecimal> priceByAssetId = assetQuotes.stream()
                .collect(Collectors.toMap(
                        quote -> quote.getAsset().getId(),
                        AssetQuote::getPrice
                ));

        return positions.map(position -> {

            BigDecimal price = priceByAssetId.get(position.getAsset().getId());
            BigDecimal totalInvested = position.getTotalInvested();
            BigDecimal marketValue = null;
            BigDecimal profitability = null;
            BigDecimal totalProfit = null;

            if (price != null) {
                marketValue = price.multiply(BigDecimal.valueOf(position.getQuantity()));

                if (totalInvested != null && totalInvested.compareTo(BigDecimal.ZERO) > 0) {

                    totalProfit = marketValue.subtract(totalInvested);

                    profitability = totalProfit
                            .divide(totalInvested, 6, RoundingMode.HALF_EVEN)
                            .multiply(BigDecimal.valueOf(100))
                            .setScale(2, RoundingMode.HALF_EVEN);
                }

            }

            return new AccountAssetResponseDTO(
                    position.getId(),
                    position.getAccount().getName(),
                    position.getAsset().getTicker(),
                    position.getQuantity(),
                    position.getAveragePrice(),
                    price,
                    profitability,
                    totalProfit,
                    totalInvested,
                    marketValue,
                    position.getAsset().getLogoUrl()
            );
        });

    }

}
