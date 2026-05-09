CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE merchants (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_wallets (
    user_id BIGINT NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0,
    currency VARCHAR(8) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_wallets_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE merchant_wallets (
    merchant_id BIGINT NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0,
    currency VARCHAR(8) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (merchant_id),
    CONSTRAINT fk_merchant_wallets_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE product_offers (
    merchant_id BIGINT NOT NULL,
    sku VARCHAR(128) NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    PRIMARY KEY (merchant_id, sku),
    CONSTRAINT fk_product_offers_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE inventories (
    merchant_id BIGINT NOT NULL,
    sku VARCHAR(128) NOT NULL,
    quantity BIGINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (merchant_id, sku),
    CONSTRAINT fk_inventory_offer FOREIGN KEY (merchant_id, sku)
        REFERENCES product_offers (merchant_id, sku),
    CONSTRAINT chk_inventory_quantity_non_negative CHECK (quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE sales_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    merchant_id BIGINT NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    placed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_sales_orders_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_sales_orders_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_sales_orders_merchant_placed ON sales_orders (merchant_id, placed_at);

CREATE TABLE sales_order_lines (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    sku VARCHAR(128) NOT NULL,
    quantity BIGINT NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    line_total DECIMAL(19, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_sales_order_lines_order FOREIGN KEY (order_id) REFERENCES sales_orders (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE wallet_ledger (
    id BIGINT NOT NULL AUTO_INCREMENT,
    party_kind VARCHAR(16) NOT NULL,
    party_id BIGINT NOT NULL,
    entry_kind VARCHAR(32) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    reference_order_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT chk_party_kind CHECK (party_kind IN ('USER', 'MERCHANT')),
    CONSTRAINT chk_entry_kind CHECK (entry_kind IN ('DEPOSIT', 'ORDER_PAYMENT', 'ORDER_REVENUE')),
    CONSTRAINT fk_wallet_ledger_order FOREIGN KEY (reference_order_id) REFERENCES sales_orders (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_wallet_ledger_party_time ON wallet_ledger (party_kind, party_id, created_at);

CREATE INDEX idx_wallet_ledger_merchant_sales ON wallet_ledger (party_kind, party_id, entry_kind, created_at);

CREATE TABLE idempotency_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    scope VARCHAR(64) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    payload TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_idempotency_scope_key (scope, idempotency_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE settlement_reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    business_date DATE NOT NULL,
    merchant_id BIGINT NOT NULL,
    currency VARCHAR(8) NOT NULL,
    orders_total DECIMAL(19, 2) NOT NULL,
    ledger_total DECIMAL(19, 2) NOT NULL,
    delta DECIMAL(19, 2) NOT NULL,
    matched BOOLEAN NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_settlement_business_merchant (business_date, merchant_id),
    CONSTRAINT fk_settlement_reports_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
