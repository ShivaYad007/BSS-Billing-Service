
-- billing account (billable entity)
CREATE TABLE billing_account (
    id                  CHAR(36) PRIMARY KEY,
    account_id           VARCHAR(50) NOT NULL,
    billing_cycle_day    INT NOT NULL CHECK (billing_cycle_day BETWEEN 1 AND 28),
    plan_code            VARCHAR(50) NOT NULL,
    tax_region           VARCHAR(50),
    status               VARCHAR(20) NOT NULL,
    created_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_account_id (account_id)
);

-- billing cycle (controlls billing run and idempotency)
CREATE TABLE billing_cycle (
    id            CHAR(36) PRIMARY KEY,
    cycle_month   CHAR(7) NOT NULL, -- YYYY-MM
    start_date    DATE NOT NULL,
    end_date      DATE NOT NULL,
    status        VARCHAR(20) NOT NULL,
    UNIQUE KEY uk_cycle_month (cycle_month)
);

-- invocie (generates invoices)
CREATE TABLE invoice (
    id                    CHAR(36) PRIMARY KEY,
    invoice_number        VARCHAR(50) NOT NULL,
    billing_account_id    CHAR(36) NOT NULL,
    billing_cycle_id      CHAR(36) NOT NULL,
    invoice_date          DATE NOT NULL,
    due_date              DATE NOT NULL,
    previous_balance      DECIMAL(10,2) DEFAULT 0.00,
    subtotal              DECIMAL(10,2) NOT NULL,
    tax_amount            DECIMAL(10,2) DEFAULT 0.00,
    total_amount          DECIMAL(10,2) NOT NULL,
    amount_due            DECIMAL(10,2) NOT NULL,
    status                VARCHAR(20) NOT NULL,
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_invoice_billing_account
        FOREIGN KEY (billing_account_id) REFERENCES billing_account(id),

    CONSTRAINT fk_invoice_billing_cycle
        FOREIGN KEY (billing_cycle_id) REFERENCES billing_cycle(id),

    UNIQUE KEY uk_invoice_number (invoice_number),
    UNIQUE KEY uk_account_cycle (billing_account_id, billing_cycle_id)
);

-- invoice_line_item (applying charges)
CREATE TABLE invoice_line_item (
    id              CHAR(36) PRIMARY KEY,
    invoice_id      CHAR(36) NOT NULL,
    description     VARCHAR(255),
    charge_type     VARCHAR(30) NOT NULL,
    start_date      DATE,
    end_date        DATE,
    quantity        INT DEFAULT 1,
    unit_price      DECIMAL(10,2) NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_line_item_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoice(id)
);

-- tax_detail (tax breakup)
CREATE TABLE tax_detail (
    id          CHAR(36) PRIMARY KEY,
    invoice_id  CHAR(36) NOT NULL,
    tax_type    VARCHAR(50) NOT NULL,
    tax_rate    DECIMAL(5,2) NOT NULL,
    tax_amount  DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_tax_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoice(id)
);

-- billing_adjustment (manual credits and debits)
CREATE TABLE billing_adjustment (
    id                    CHAR(36) PRIMARY KEY,
    billing_account_id    CHAR(36) NOT NULL,
    invoice_id            CHAR(36),
    adjustment_type       VARCHAR(20) NOT NULL,
    amount                DECIMAL(10,2) NOT NULL,
    reason                VARCHAR(255),
    created_by            VARCHAR(50),
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_adjustment_account
        FOREIGN KEY (billing_account_id) REFERENCES billing_account(id),

    CONSTRAINT fk_adjustment_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoice(id)
);

-- payment_snapshot (read-only payment status mirror)
CREATE TABLE payment_snapshot (
    id              CHAR(36) PRIMARY KEY,
    invoice_id      CHAR(36) NOT NULL,
    payment_status  VARCHAR(20) NOT NULL,
    paid_amount     DECIMAL(10,2) DEFAULT 0.00,
    last_updated    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_invoice
        FOREIGN KEY (invoice_id) REFERENCES invoice(id),
    UNIQUE KEY uk_invoice_payment (invoice_id)
);

 
 


