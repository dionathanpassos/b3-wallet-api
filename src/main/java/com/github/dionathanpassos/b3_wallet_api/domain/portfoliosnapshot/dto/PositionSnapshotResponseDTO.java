package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PositionSnapshotResponseDTO(
        Long id,
        String accountName,
        LocalDate snapshotDate,
        BigDecimal totalInvested,
        BigDecimal totalMarketValue
) {
}
