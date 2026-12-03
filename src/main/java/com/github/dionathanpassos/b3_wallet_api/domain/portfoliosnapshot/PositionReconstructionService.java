package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot.dto.PositionReconstructionResponseDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.Asset;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.Transaction;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.TransactionRepository;
import com.github.dionathanpassos.b3_wallet_api.domain.transaction.TransactionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PositionReconstructionService {

    private final TransactionRepository transactionRepository;

    public List<PositionReconstructionResponseDTO> reconstructPosition(Account account, List<Transaction> transactions) {

        Map<Asset, List<Transaction>> transactionsByAsset = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getAsset));

        List<PositionReconstructionResponseDTO> reconstructedPositions = new ArrayList<>();

        for (Map.Entry<Asset, List<Transaction>> entry : transactionsByAsset.entrySet()) {
            Asset asset = entry.getKey();
            List<Transaction> assetTransactions = entry.getValue();

            BigDecimal totalQuantity = BigDecimal.ZERO;
            BigDecimal totalInvested = BigDecimal.ZERO;
            BigDecimal averagePrice = BigDecimal.ZERO;

            for (Transaction transaction : assetTransactions) {

                if (transaction.getType() == TransactionType.BUYING) {
                    totalInvested = totalInvested.add(transaction.getTotalAmount());
                    totalQuantity = totalQuantity.add(BigDecimal.valueOf(transaction.getQuantity()));

                    if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
                        averagePrice = totalInvested.divide(totalQuantity, 8, RoundingMode.HALF_UP);
                    }

                } else if (transaction.getType() == TransactionType.SELLING) {
                    totalQuantity = totalQuantity.subtract(BigDecimal.valueOf(transaction.getQuantity()));

                    if (totalQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                        totalQuantity = BigDecimal.ZERO;
                        totalInvested = BigDecimal.ZERO;
                        averagePrice = BigDecimal.ZERO;
                    } else {
                        totalInvested = averagePrice.multiply(totalQuantity);
                    }
                    
                }
            }

            if (totalQuantity.compareTo(BigDecimal.ZERO) > 0) {
                reconstructedPositions.add(
                        new PositionReconstructionResponseDTO(
                                asset,
                                totalQuantity.longValue(),
                                totalInvested,
                                averagePrice
                        )
                );
            }

        }

        return reconstructedPositions;

    }
}
