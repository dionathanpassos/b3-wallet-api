package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot.dto;

import com.github.dionathanpassos.b3_wallet_api.domain.asset.Asset;

import java.math.BigDecimal;

public record PositionReconstructionResponseDTO(
        Asset asset,
        Long quantity,
        BigDecimal totalInvested,
        BigDecimal averagePrice
) {
}
