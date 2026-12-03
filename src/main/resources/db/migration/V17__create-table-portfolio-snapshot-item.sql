CREATE TABLE tb_portfolio_snapshot_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    snapshot_id BIGINT NOT NULL,
    asset_id BIGINT NOT NULL,
    quantity BIGINT NOT NULL,
    average_price DECIMAL(19,2) NOT NULL,
    closing_price DECIMAL(19,2) NOT NULL,
    total_invested DECIMAL(19,2) NOT NULL,
    total_market_value DECIMAL(19,2) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_snapshot_item_snapshot_id FOREIGN KEY (snapshot_id) REFERENCES tb_portfolio_snapshot(id),
    CONSTRAINT fk_snapshot_item_asset_id FOREIGN KEY (asset_id) REFERENCES tb_assets(id),
    CONSTRAINT uk_snapshot_item_snapshot_asset UNIQUE (snapshot_id, asset_id)
);