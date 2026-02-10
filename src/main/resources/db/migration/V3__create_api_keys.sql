CREATE TABLE api_keys (
    key_id      VARCHAR(32)  PRIMARY KEY,
    secret_hash VARCHAR(64)  NOT NULL,
    plan        VARCHAR(10)  NOT NULL DEFAULT 'FREE',
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
