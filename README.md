# StockPickUp

High-scale, event-driven stock analysis "research lab" — ingest market and fundamental data, run it through technical and AI analysis, and produce structured BUY / SELL / HOLD proposals.

## How it works

```
FMP (quotes + financials) → Ingestor → Kafka (stock-snapshots) → Analyzer → StockProposal
```

1. **Ingestor** pulls quotes and annual income statements from Financial Modeling Prep (FMP) with a reactive `WebClient`, rate-limited to 250 requests/day (Resilience4j), and publishes `StockSnapshot` events to the `stock-snapshots` Kafka topic.
2. **Analyzer** consumes snapshots, keeps only `TECHNOLOGY` and `AI_INFRASTRUCTURE` sectors, applies an RSI(14) < 70 gate (ta4j), then asks an LLM (Spring AI, OpenAI `gpt-4o`) for a structured recommendation: action, reasoning, and confidence score.

## Modules

| Module | What it does |
| --- | --- |
| `common` | Shared models: the `StockSnapshot` record (ticker, price, revenueGrowth, debtToEquity, capexGrowth, sector) and the `SectorContext` enum |
| `ingestor` | FMP client (`FmpClient`) + Kafka producer (`StockDataProducer`) |
| `analyzer` | Kafka consumer (`StockAnalysisConsumer`), RSI gate (`TechnicalAnalysisService`), AI analyst (`AiAnalystService`) |

## Tech stack

- Java 25 (virtual threads enabled in the ingestor), Spring Boot 4.0.5
- Spring AI 2.0.0-M6 (OpenAI), Spring for Apache Kafka
- Redpanda (Kafka-compatible event bus) + Cassandra 5.0
- ta4j 0.15 (technical indicators), Resilience4j 2.2.0 (rate limiting)
- JUnit 5 + MockWebServer for tests

## Prerequisites

- JDK 25 and Maven
- Docker and Docker Compose (for Redpanda + Cassandra)
- An FMP API key and an OpenAI API key

## Quick start

```bash
# 1. Start the infrastructure (Redpanda on localhost:19092, Cassandra on 9042)
docker compose up -d

# 2. Set API keys
export FMP_API_KEY=<your-fmp-key>
export OPENAI_API_KEY=<your-openai-key>

# 3. Build
mvn clean install

# 4. Run each service (from your IDE, or java -jar once packaged):
#    - com.stockpickup.ingestor.IngestorApplication
#    - com.stockpickup.analyzer.AnalyzerApplication
```

## Configuration

| Setting | Where | Default |
| --- | --- | --- |
| FMP base URL | `ingestor/src/main/resources/application.yml` | `https://financialmodelingprep.com/api/v3` |
| FMP rate limit | same | 250 requests / day |
| Kafka bootstrap servers | both services | `localhost:19092` |
| Kafka topic | `stock-snapshots` | — |
| Analyzer consumer group | `analyzer-group` | — |
| LLM model | `analyzer/src/main/resources/application.yml` | `gpt-4o` |

## Status / what's next

- Ingestion isn't triggered yet — `FmpClient` is built, but no scheduler or endpoint invokes it.
- The RSI gate currently builds its 14-day series from simulated prices around the current quote (no historical bars yet); real history is the next step.
- Cassandra is provisioned in `docker-compose.yml`, but no persistence or RAG-over-filings code is wired up yet (see `docs/spec.md` for the intended design).
- Proposals are logged by the analyzer; there is no API or store for them yet.

## Spec

Design details live in [docs/spec.md](docs/spec.md).
