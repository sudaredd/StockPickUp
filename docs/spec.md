# Project StockPickUp Specification 2026

## 1. Overview
Project StockPickUp is a high-performance, event-driven "Research Lab" designed for stock analysis. It leverages a multi-agent architecture to ingest financial data, perform AI-augmented analysis, and execute technical strategies while respecting API rate limits.

## 2. Technical Stack
- **Language**: Java 25 (targeting Lilliput memory optimizations)
- **Framework**: Spring Boot 4.0.5
- **AI Integration**: Spring AI 2.0.0-RC1
- **Event Streaming**: Redpanda (Kafka-compatible)
- **Database**: Cassandra 5.0 (with Vector Search enabled)
- **Technical Indicators**: ta4j

## 3. Architecture
The system consists of three primary modules:

### 3.1 Ingestor (Agent A)
- **Purpose**: Pulls ticker data (NASDAQ/NYSE) and financial statements from Financial Modeling Prep (FMP).
- **Key Components**:
    - `FmpClient`: Reactive `WebClient` implementation.
    - **Rate Limiting**: Resilience4j RateLimiter configured for 250 requests/day, compatible with Virtual Threads.
    - **Producer**: Pushes `StockSnapshot` events to the `stock-snapshots` topic.

### 3.2 Analyst (Agent B)
- **Purpose**: Listens to Kafka, fetches 10-K filings, and uses RAG (Retrieval-Augmented Generation) with Cassandra vector store.
- **Key Components**:
    - Spring AI integration with OpenAI.
    - RAG pipeline for fundamental analysis.

### 3.3 Strategy Engine (Agent C)
- **Purpose**: Combines technical indicators with AI fundamental reasoning for Buy/Sell decisions.
- **Key Components**:
    - `ta4j` for RSI, MACD, and other technical signals.

## 4. Data Models (Common Module)

### 4.1 StockSnapshot (Java 25 Record)
- `ticker`: String
- `price`: BigDecimal
- `revenueGrowth`: BigDecimal
- `debtToEquity`: BigDecimal
- `capexGrowth`: BigDecimal
- `sector`: SectorContext

### 4.2 SectorContext (Enum)
Includes standard sectors and a specialized `AI_INFRASTRUCTURE` classification.

## 5. Infrastructure (Docker)
- **Redpanda**: Kafka-compatible event bus.
- **Cassandra 5.0**: Persistent storage with SAI (Storage Attached Index) for vector search.

## 6. Verification Plan
- **Unit Testing**: JUnit 5 with MockWebServer for API client validation.
- **Integration Testing**: Testcontainers for Kafka/Cassandra if applicable.
