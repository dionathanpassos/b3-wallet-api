package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "tb_portfolio_snapshot",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_snapshot_account_snapshotDate",
                        columnNames = {"account_id", "snapshot_date"}
                )
        }
)
@Getter
public class PortfolioSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false )
    private Account account;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "total_invested", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalInvested;

    @Column(name = "total_market_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalMarketValue;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PortfolioSnapshot() {}

    public static PortfolioSnapshot create(
            Account account,
            LocalDate snapshotDate,
            BigDecimal totalInvested,
            BigDecimal totalMarketValue
    ) {
        PortfolioSnapshot portfolioSnapshot = new PortfolioSnapshot();

        portfolioSnapshot.account = account;
        portfolioSnapshot.snapshotDate = snapshotDate;
        portfolioSnapshot.totalInvested = totalInvested;
        portfolioSnapshot.totalMarketValue = totalMarketValue;

        return portfolioSnapshot;
    }

    public void update(
            BigDecimal totalInvested,
            BigDecimal totalMarketValue
    ) {
        this.totalInvested = totalInvested;
        this.totalMarketValue = totalMarketValue;
    }
}
