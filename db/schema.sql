-- Mini CRM schema (PostgreSQL)
-- Development only: drops and recreates all tables.
DROP TABLE IF EXISTS activities, deals, contacts, accounts, users CASCADE;

CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'SALES_REP')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE accounts (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(200) NOT NULL,
    industry   VARCHAR(100),
    website    VARCHAR(255),
    owner_id   BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE contacts (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(255),
    phone      VARCHAR(30),
    job_title  VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE deals (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id          BIGINT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    contact_id          BIGINT REFERENCES contacts(id) ON DELETE SET NULL,
    owner_id            BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    title               VARCHAR(200) NOT NULL,
    amount              NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (amount >= 0),
    stage               VARCHAR(20) NOT NULL DEFAULT 'LEAD'
                        CHECK (stage IN ('LEAD', 'QUALIFIED', 'WON', 'LOST')),
    expected_close_date DATE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE activities (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    deal_id       BIGINT NOT NULL REFERENCES deals(id) ON DELETE CASCADE,
    user_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    type          VARCHAR(20) NOT NULL CHECK (type IN ('CALL', 'EMAIL', 'MEETING', 'NOTE')),
    notes         TEXT,
    activity_date TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Indexes for foreign keys (joins) and common filters / search
CREATE INDEX idx_accounts_owner      ON accounts(owner_id);
CREATE INDEX idx_accounts_name       ON accounts(LOWER(name));
CREATE INDEX idx_contacts_account    ON contacts(account_id);
CREATE INDEX idx_contacts_last_name  ON contacts(LOWER(last_name));
CREATE INDEX idx_deals_account       ON deals(account_id);
CREATE INDEX idx_deals_owner_stage   ON deals(owner_id, stage);
CREATE INDEX idx_deals_stage         ON deals(stage);
CREATE INDEX idx_activities_deal     ON activities(deal_id, activity_date DESC);