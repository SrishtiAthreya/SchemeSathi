-- Structured scheme catalogue. Free text lives in vector_store; this table holds
-- the facts we filter on (eligibility rules) and display (names in 3 languages).
CREATE TABLE scheme (
    id                     BIGSERIAL PRIMARY KEY,
    code                   VARCHAR(64)  NOT NULL UNIQUE,
    name_en                VARCHAR(255) NOT NULL,
    name_hi                VARCHAR(255),
    name_mr                VARCHAR(255),
    summary_en             TEXT,
    ministry               VARCHAR(255),
    category               VARCHAR(64),
    state                  VARCHAR(64),          -- NULL = central scheme
    official_url           VARCHAR(512),

    -- Eligibility rules (NULL / empty = no restriction on that attribute)
    min_age                INTEGER,
    max_age                INTEGER,
    max_annual_income      BIGINT,               -- rupees per year, family income
    allowed_genders        VARCHAR(255),         -- comma separated: FEMALE,MALE,OTHER
    allowed_occupations    VARCHAR(512),         -- comma separated: FARMER,STUDENT,...
    allowed_states         VARCHAR(512),         -- comma separated: MAHARASHTRA,...
    requires_verification  BOOLEAN NOT NULL DEFAULT FALSE,
    verification_note      TEXT,

    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE source_document (
    id            BIGSERIAL PRIMARY KEY,
    document_key  VARCHAR(128) NOT NULL UNIQUE,
    scheme_id     BIGINT NOT NULL REFERENCES scheme (id) ON DELETE CASCADE,
    title         VARCHAR(512) NOT NULL,
    language      VARCHAR(8)   NOT NULL,
    source_url    VARCHAR(1024),
    clause_count  INTEGER NOT NULL DEFAULT 0,
    chunk_count   INTEGER NOT NULL DEFAULT 0,
    ingested_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX source_document_scheme ON source_document (scheme_id);
