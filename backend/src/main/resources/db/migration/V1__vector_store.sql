-- Extensions required by Spring AI's PgVectorStore.
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- One row = one chunk of one clause of one scheme document.
-- Layout matches what Spring AI's PgVectorStore reads and writes.
-- If you change EMBEDDING_DIMENSIONS, change vector(1536) here too (in a new migration).
CREATE TABLE IF NOT EXISTS vector_store (
    id        uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    content   text,
    metadata  json,
    embedding vector(1536)
);

-- HNSW = approximate nearest-neighbour index, fast cosine search over many chunks.
CREATE INDEX IF NOT EXISTS vector_store_embedding_hnsw
    ON vector_store USING hnsw (embedding vector_cosine_ops);

-- Lets us delete/replace all chunks of one document quickly when it is re-ingested.
CREATE INDEX IF NOT EXISTS vector_store_document_key
    ON vector_store ((metadata ->> 'documentKey'));
