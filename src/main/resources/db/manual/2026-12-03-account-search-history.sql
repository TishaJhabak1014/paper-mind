-- Apply to existing PostgreSQL databases when schema auto-update is disabled.
CREATE TABLE IF NOT EXISTS user_account (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    display_name VARCHAR(160),
    password_hash VARCHAR(255),
    google_subject VARCHAR(255),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT uk_user_account_email UNIQUE (email),
    CONSTRAINT uk_user_account_google_subject UNIQUE (google_subject)
);

CREATE TABLE IF NOT EXISTS saved_search (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES user_account(id),
    prompt VARCHAR(1000) NOT NULL,
    graph_view_type VARCHAR(24) NOT NULL,
    selected_filter VARCHAR(24),
    graph_id VARCHAR(255),
    result_json TEXT NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS account_session (
    id BIGSERIAL PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES user_account(id),
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT uk_account_session_token_hash UNIQUE (token_hash)
);

CREATE INDEX IF NOT EXISTS idx_saved_search_account_created
    ON saved_search (account_id, created_at DESC);
