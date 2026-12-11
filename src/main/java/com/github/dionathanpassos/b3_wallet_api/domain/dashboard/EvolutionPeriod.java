package com.github.dionathanpassos.b3_wallet_api.domain.dashboard;

import java.time.LocalDate;

public enum EvolutionPeriod {
    SIX_MONTHS(6),
    TWELVE_MONTHS(12),
    ALL(null);

    private final Integer months;

    EvolutionPeriod(Integer months) {
        this.months = months;
    }

    public LocalDate getStartDate() {
        if (months == null) {
            return LocalDate.of(1900, 1, 1);
        }

        return LocalDate.now().minusMonths(months - 1).withDayOfMonth(1);
    }
}
