CREATE TABLE IF NOT EXISTS link (
    id          UUID PRIMARY KEY,
    slug        VARCHAR(32)  NOT NULL UNIQUE,
    target_url  TEXT         NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT link_slug_len_chk CHECK (char_length(slug) BETWEEN 4 AND 32),
    CONSTRAINT link_slug_pattern_chk CHECK (slug ~ '^[A-Za-z0-9]+$' OR slug REGEXP '^[A-Za-z0-9]+$')
);