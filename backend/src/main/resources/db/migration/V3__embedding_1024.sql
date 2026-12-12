-- Switch embeddings from 1536 numbers (OpenAI text-embedding-3-small default)
-- to 1024 numbers (bge-m3 via Ollama).
--
-- An embedding column has ONE fixed size. Vectors from a different model, or of a
-- different size, cannot be compared with the old ones, so every chunk must be
-- re-embedded: we empty the table and re-run the ingestion scripts afterwards.
--
-- Going back to OpenAI later? text-embedding-3-small can also produce 1024 numbers:
-- set spring.ai.openai.embedding.options.dimensions=1024 and no migration is needed.

DROP INDEX IF EXISTS vector_store_embedding_hnsw;

TRUNCATE TABLE vector_store;
DELETE FROM source_document;

ALTER TABLE vector_store ALTER COLUMN embedding TYPE vector(1024);

CREATE INDEX vector_store_embedding_hnsw
    ON vector_store USING hnsw (embedding vector_cosine_ops);
