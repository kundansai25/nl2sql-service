# NL2SQL — Natural Language to SQL Query Service

A backend service that turns plain-English questions into **safe, read-only SQL**, runs them against a live database, and returns the results as JSON. Built with Java 17 and Spring Boot, with a pluggable LLM provider, AST-based safety validation, and Caffeine caching.

> Example: `"What are the top products by units sold?"` → validated `SELECT ... GROUP BY ... ORDER BY ... LIMIT 5` → JSON rows.

---

## Why this project is interesting

LLMs can write SQL, but letting a model's raw output touch a production database is dangerous. This service is built around that problem: **every generated statement is treated as untrusted** and must pass two independent safety layers before it executes.

- **AST-validated, read-only by design** — generated SQL is parsed with JSqlParser and rejected unless it is a single `SELECT`. A keyword denylist blocks all DDL/DML, and stacked statements are refused.
- **Pluggable LLM provider** — swap between an offline deterministic stub (default, no API key needed) and the Anthropic Messages API via one config property. New providers implement a single interface.
- **Schema-grounded prompting** — the live database schema is introspected and injected into the system prompt so the model only references real tables and columns.
- **Caching that mirrors production** — schema introspection and per-question SQL generation are cached with Caffeine (TTL + size bounds), cutting redundant LLM round-trips.
- **Bounded execution** — a hard row cap protects the service from runaway result sets.

## Architecture

```
POST /api/query
      │
      ▼
QueryExecutionService
      │
      ├── SqlGenerationService ──► SchemaService (introspect + cache)
      │         │
      │         ├── LlmClient (stub | anthropic)   ← generates SQL
      │         └── SqlValidationService           ← AST + denylist guard
      │
      └── JdbcTemplate (bounded, read-only SELECT) ──► JSON result
```

## Tech stack

| Area            | Choice                                              |
|-----------------|-----------------------------------------------------|
| Language        | Java 17                                              |
| Framework       | Spring Boot 3 (Web, JDBC, Validation, Cache)         |
| SQL safety      | JSqlParser (AST validation)                          |
| Caching         | Caffeine                                             |
| Databases       | H2 (default, in-memory) · PostgreSQL (production)    |
| LLM             | Anthropic Messages API (pluggable) · offline stub    |
| API docs        | springdoc / Swagger UI                               |
| Containerization| Multi-stage Docker build · docker-compose            |

## Running locally

No API key required — the default `stub` provider runs the full pipeline offline.

```bash
mvn spring-boot:run
```

Then:

```bash
# Ask a question
curl -s localhost:8080/api/query \
  -H 'Content-Type: application/json' \
  -d '{"question": "What are the top products by units sold?"}' | jq

# Inspect the schema the model is grounded on
curl -s localhost:8080/api/schema | jq
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

### Using a real LLM

**Gemini (free tier — recommended):**
```bash
export LLM_PROVIDER=gemini
export GEMINI_API_KEY=your-key-from-aistudio.google.com
mvn spring-boot:run
```

**Anthropic Claude:**
```bash
export LLM_PROVIDER=anthropic
export ANTHROPIC_API_KEY=sk-ant-...
mvn spring-boot:run
```

### Docker

```bash
docker compose up --build
```

## API

| Method | Path          | Description                                   |
|--------|---------------|-----------------------------------------------|
| POST   | `/api/query`  | Convert a question to SQL, execute, return rows |
| GET    | `/api/schema` | Return the introspected schema                |
| GET    | `/api/health` | Liveness check                                |

**Response shape:**

```json
{
  "question": "What are the top products by units sold?",
  "generatedSql": "SELECT p.name, SUM(oi.quantity) AS units_sold FROM ...",
  "columns": ["name", "units_sold"],
  "rows": [{ "name": "Mechanical Keyboard", "units_sold": 4 }],
  "rowCount": 5,
  "executionMs": 3,
  "cached": false
}
```

## Safety model

A generated statement is executed **only if** it:

1. Contains no forbidden keyword (`INSERT`, `UPDATE`, `DELETE`, `DROP`, `ALTER`, `CREATE`, `TRUNCATE`, `GRANT`, `CALL`, …).
2. Is a single statement (stacked statements separated by `;` are rejected).
3. Parses as a `SELECT` under JSqlParser's AST.

Anything else returns `422 Unprocessable Entity` and never reaches the database.

## Tests

```bash
mvn test
```

Covers the safety validator (denylist, AST, fence/stacked-statement handling) and an end-to-end test of the query endpoint against the in-memory sample database.

## Project layout

```
src/main/java/com/kundansai/nl2sql
├── controller   # HTTP endpoints
├── service      # generation, validation, schema, execution
├── llm          # provider interface + Anthropic / stub implementations
├── config       # Caffeine cache config
├── dto          # request/response records
└── exception    # safety exception + global handler
```

## License

MIT
