# SchemeSathi — Multilingual RAG Assistant for Welfare Schemes

**Java 21 · Spring Boot 3.5 · Spring AI · PostgreSQL + pgvector · React · Python**

SchemeSathi answers questions about Indian government welfare schemes in **English, Hindi and Marathi**, with **clause-level citations** — so citizens can find schemes they qualify for without reading long government PDFs.

```
Citizen: माझ्या कुटुंबाकडे चारचाकी गाडी आहे, मला लाडकी बहीण योजनेचा लाभ मिळेल का?
SchemeSathi: नाही. ज्या कुटुंबातील सदस्याच्या नावावर चारचाकी वाहन (ट्रॅक्टर वगळून) नोंदणीकृत आहे,
             त्या महिला या योजनेसाठी अपात्र आहेत [1].
   [1] Majhi Ladki Bahin — शासन निर्णय, कलम 4 (अपात्रता), पान 2
```

## Features

- **Ask in your language**: questions in EN / HI / MR; the language is auto-detected (or chosen in the UI) and the answer comes back in the same language.
- **Cross-lingual retrieval**: a Hindi question finds the right clause in an English PDF (or a Marathi GR), using a multilingual embedding model plus an LLM query rewrite to English.
- **Clause-level citations**: every fact in the answer carries a `[S#]` marker that maps to a scheme, document, clause number and page. Invented markers are stripped server-side.
- **Refuses instead of guessing**: if no clause supports an answer, the user gets a fixed "not found, check the official portal / CSC" message in their language.
- **Find schemes for me**: a deterministic rule engine (age, gender, income, occupation, state) lists schemes a citizen *likely* qualifies for, with reasons — no LLM involved in the yes/no.
- **Ingestion pipeline (Python)**: PDF → cleaned text → numbered clauses → backend, which chunks, embeds and stores them in pgvector. Re-ingesting a document replaces the old version.
- **Evaluation script**: measures retrieval hit-rate, groundedness, refusal rate and language match.

## Architecture

```
                ┌───────────── Python ingestion ─────────────┐
 official PDF ─►│ pdf_extract → clause_splitter → client     │──POST /api/admin/ingest──┐
                └────────────────────────────────────────────┘                          │
                                                                                        ▼
┌──────────── React (Vite) ────────────┐        ┌──────────── Spring Boot ────────────────────────┐
│ Chat · citations · eligibility form  │──/api─►│ IngestionService: chunk → embed → pgvector       │
│ EN / HI / MR UI                      │        │ RagService: detect lang → rewrite → retrieve      │
└──────────────────────────────────────┘        │            → prompt → LLM → validate citations    │
                                                │ EligibilityService: rule engine                   │
                                                └───────────┬───────────────────────┬───────────────┘
                                                            │ Spring AI             │ JPA / Flyway
                                                    OpenAI-compatible API     PostgreSQL + pgvector
                                                    (chat + embeddings)       (scheme, source_document,
                                                                               vector_store)
```

## Project layout

```
SchemeSathi/
├── pom.xml                      # Maven aggregator (open this folder in IntelliJ)
├── backend/                     # Spring Boot app (Java 21)
│   └── src/main/java/com/schemesathi/
│       ├── config/              # AppProperties, ChatClient bean, CORS, admin-key guard
│       ├── scheme/              # Scheme + SourceDocument entities, /api/schemes
│       ├── eligibility/         # Rule engine, /api/eligibility
│       ├── ingestion/           # ClauseChunker, IngestionService, /api/admin/ingest
│       └── rag/                 # LanguageDetector, QueryRewriter, ClauseRetriever,
│                                # PromptFactory, CitationExtractor, RagService, /api/chat
├── frontend/                    # React + Vite
├── ingestion/                   # Python: PDF → clauses → backend, seeding, evaluation
├── sample_data/                 # 3 development sample schemes (EN + MR) in ingest-payload format
├── docker-compose.yml           # PostgreSQL 16 + pgvector
└── .env.example
```

## Prerequisites

- JDK 21 and IntelliJ IDEA (Community or Ultimate; Maven support is bundled)
- Docker Desktop (for PostgreSQL + pgvector)
- Node.js 20+
- Python 3.10+
- An OpenAI API key with a few dollars of credit (or, optionally, free local models via [Ollama](https://ollama.com/download))

## Run it

### 1. Configure

```bash
cp .env.example .env     # Windows: copy .env.example .env
```

Put your OpenAI key in `.env` (`OPENAI_API_KEY=...`).

### 1b. Optional: free local models with Ollama instead of OpenAI

Install Ollama from <https://ollama.com/download>, then from the repository root:

```bash
ollama pull bge-m3                                   # embeddings, multilingual, 1024 dimensions (~1.2 GB)
ollama pull gemma3:4b                                # chat model, multilingual (~3.3 GB)
ollama create schemesathi-chat -f ollama/Modelfile   # gemma3:4b with an 8k context window
ollama list                                          # should show bge-m3 and schemesathi-chat
```

Ollama runs in the background on <http://localhost:11434>. With 16 GB+ RAM you can use `gemma3:12b` in `ollama/Modelfile` for better Hindi/Marathi answers.

Then switch the model block in `.env` to the Ollama values (see `.env.example`) and restart the backend.

### 2. Database

```bash
docker compose up -d
```

Flyway creates the `vector`, `hstore`, `uuid-ossp` extensions and all tables on first start.

### 3. Backend (IntelliJ IDEA)

1. **File → Open…** → select the `SchemeSathi` folder → *Open as Project*. IntelliJ imports the Maven project.
2. **File → Project Structure → Project → SDK**: choose a **JDK 21**.
3. Run **`SchemeSathiApplication`** (a shared run configuration is included in `.run/`; or right-click `SchemeSathiApplication.java` → Run).
4. Check: <http://localhost:8080/actuator/health> → `{"status":"UP"}`.

From a terminal instead: `mvn -pl backend spring-boot:run` (from the repo root).

### 4. Load sample knowledge

```bash
cd ingestion
python -m venv .venv
# Windows: .venv\Scripts\activate    macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
python seed_samples.py
```

### 5. Frontend

```bash
cd frontend
npm install
npm run dev
```

Open <http://localhost:5173>.

## Ingesting real scheme PDFs

1. Download the official guidelines / GR PDF into `ingestion/pdfs/` (git-ignored).
2. Copy `ingestion/manifests/pm_kisan.yaml` and fill in the scheme code, names and eligibility rules.
3. Preview the clauses, then ingest:

```bash
python ingest_pdf.py --manifest manifests/my_scheme.yaml --pdf pdfs/my_scheme.pdf --dry-run
python ingest_pdf.py --manifest manifests/my_scheme.yaml --pdf pdfs/my_scheme.pdf
```

Scanned PDFs have no text layer: run OCR first, e.g. `ocrmypdf --language eng+hin+mar in.pdf out.pdf`.

> ⚠️ The files in `sample_data/` are simplified paraphrases written for development and testing. They are **not** official text. Replace them with official documents before showing answers to real users.

## API

| Method | Path | Body / notes |
|---|---|---|
| `POST` | `/api/chat` | `{ "question": "...", "language": "hi", "schemeCode": "PM_KISAN", "history": [{ "role": "user", "content": "..." }] }` — `language`, `schemeCode` and `history` are optional |
| `GET` | `/api/schemes` | List schemes with their ingested documents |
| `GET` | `/api/schemes/{code}` | One scheme |
| `POST` | `/api/eligibility?includeIneligible=false` | `{ "age": 30, "gender": "FEMALE", "occupation": "FARMER", "state": "MAHARASHTRA", "annualIncome": 200000 }` |
| `POST` | `/api/admin/ingest` | Header `X-Admin-Key`. Scheme + document + clauses (see `sample_data/*.json`) |
| `DELETE` | `/api/admin/documents/{documentKey}` | Header `X-Admin-Key`. Removes a document and its chunks |

## Tests and evaluation

```bash
mvn -pl backend test                # chunker, citation extractor, language detector, eligibility rules
cd ingestion && pytest              # clause splitter, PDF text cleaning
python evaluate.py --verbose        # needs backend running + seeded data
```

## Configuration

All settings live in `backend/src/main/resources/application.yml` and can be overridden with environment variables / `.env`.

| Setting | Default | Meaning |
|---|---|---|
| `schemesathi.rag.top-k` | 6 | Clauses given to the LLM per question |
| `schemesathi.rag.similarity-threshold` | 0.30 | Minimum cosine similarity for a clause to count |
| `schemesathi.rag.max-chunk-chars` | 1200 | Longer clauses are split on sentence boundaries |
| `schemesathi.rag.query-rewrite-enabled` | true | Rewrite HI/MR or follow-up questions into an English search query |
| `OPENAI_BASE_URL` | https://api.openai.com | OpenAI, or any OpenAI-compatible API (e.g. Ollama) |
| `CHAT_MODEL` | gpt-4o-mini | Answer-generation model |
| `EMBEDDING_MODEL` / `EMBEDDING_DIMENSIONS` | text-embedding-3-small / 1024 | Must match the `vector(1024)` column; a different size needs a new Flyway migration |

## Roadmap

- Hybrid search (pgvector + PostgreSQL full-text) for exact terms like scheme names and form numbers
- Re-ranking retrieved clauses with a cross-encoder
- Streaming answers (Server-Sent Events)
- Voice input/output for low-literacy users
- Admin UI for uploading PDFs
