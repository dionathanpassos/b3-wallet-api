package com.github.dionathanpassos.b3_wallet_api.domain.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DashboardEvolutionDTO(
        LocalDate snapshotDate,
        BigDecimal totalInvested,
        BigDecimal totalMarketValue
) {
}
