package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.asset.Asset;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "tb_portfolio_snapshot_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_snapshot_item_snapshot_asset",
                        columnNames = {"snapshot_id", "asset_id"}
                )
        }
)
@Getter
public class PortfolioSnapshotItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "snapshot_id", nullable = false)
    PortfolioSnapshot snapshot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id",nullable = false)
    Asset asset;

    @Column(nullable = false)
    private Long quantity;

    @Column(name = "average_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal averagePrice;

    @Column(name = "closing_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal closingPrice;

    @Column(name = "total_invested", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalInvested;

    @Column(name = "total_market_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalMarketValue;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PortfolioSnapshotItem() {}

    public static PortfolioSnapshotItem create(
            PortfolioSnapshot snapshot,
            Asset asset,
            Long quantity,
            BigDecimal averagePrice,
            BigDecimal closingPrice,
            BigDecimal totalInvested,
            BigDecimal marketValue

    ) {

        PortfolioSnapshotItem item = new PortfolioSnapshotItem();

        item.snapshot = snapshot;
        item.asset = asset;
        item.quantity = quantity;
        item.averagePrice = averagePrice;
        item.closingPrice = closingPrice;
        item.totalInvested = totalInvested;
        item.totalMarketValue = marketValue;

        return item;

    }
}
