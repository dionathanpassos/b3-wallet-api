package com.github.dionathanpassos.b3_wallet_api.domain.accountasset.dto;

import java.math.BigDecimal;

public record AccountAssetResponseDTO(
        Long id,
        String accountName,
        String ticker,
        Long quantity,
        BigDecimal averagePrice,
        BigDecimal price,
        BigDecimal profitability,
        BigDecimal totalProfit,
        BigDecimal totalInvested,
        BigDecimal totalMarketValue,
        String logoUrl
) {
}
