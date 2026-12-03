CREATE TABLE tb_portfolio_snapshot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    account_id BIGINT NOT NULL,
    snapshot_date DATE NOT NULL,

    total_invested DECIMAL(19,2) NOT NULL,
    total_market_value DECIMAL(19,2) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_snapshot_account FOREIGN KEY (account_id) REFERENCES tb_accounts(id),
    CONSTRAINT uk_snapshot_account_snapshotDate UNIQUE (account_id, snapshot_date)
);