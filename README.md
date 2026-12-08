# OpsPilot AI Assistant

Spring Boot AI-powered ticket investigation microservice. It consumes ticket-created Kafka events, retrieves evidence from the Knowledge Service REST API, builds a constrained RAG prompt, invokes a configurable Ollama/Spring AI chat model, validates structured JSON, persists the result in `ai_db`, and publishes an investigation completion event.

## Architecture

- `messaging/consumer`: Kafka ticket event ingestion.
- `service/investigation`: persistence and orchestration.
- `service/rag`: Knowledge Service retrieval.
- `service/prompt`: evidence-constrained prompt construction.
- `client`: timeout-configured `RestClient` integration.
- `messaging/producer`: completion event publishing.
- `entity/repository`: JPA investigation persistence.
- `dto`: event and AI response contracts.

The AI Assistant has no direct database access to Ticket or Knowledge services.

## Kafka

Consumes `opspilot.ticket.created` in consumer group `opspilot-ai-investigator`. JSON deserialization uses `TicketCreatedEvent`. The eventId is unique in the database and checked before processing.

A bounded error handler retries recoverable failures three times with a one-second delay and routes exhausted records to the Kafka dead-letter topic. Invalid ticket events are permanent and are not retried. Provider-not-configured and invalid-model-output conditions are stored as FAILED investigations rather than retried. Knowledge outage and infrastructure failures may be retried.

Completion topic: `opspilot.investigation.completed`. Database commit and Kafka delivery are independent; exactly-once processing is not claimed.

## RAG workflow

1. Validate ticket event.
2. Check eventId duplicate protection.
3. Retrieve top-K evidence from `POST http://localhost:8082/api/v1/knowledge/search`.
4. Build an evidence-constrained prompt.
5. Call the configured Spring AI chat model.
6. Parse and validate `InvestigationResult` JSON.
7. Store summary and JSONB result.
8. Publish completion event.

The prompt requires evidence-only reasoning, distinguishes hypotheses, disallows fabricated citations or executed actions, and prohibits arbitrary SQL or shell commands.

## Structured result

```json
{"ticketId":"UUID","summary":"...","category":"PAYMENT","probableCauses":[{"cause":"Database connection timeout","reasoning":"...","confidence":"MEDIUM"}],"recommendedActions":["Check database connectivity"],"evidence":[{"documentName":"payment-troubleshooting.pdf","chunkIndex":2,"supportingText":"Check database connectivity and service dependencies."}],"insufficientInformation":false}
```

## Provider configuration

The default integration is Spring AI Ollama and requires no credentials.

- `AI_LLM_ENABLED=false`
- `OLLAMA_BASE_URL=http://localhost:11434`
- `OLLAMA_CHAT_MODEL=llama3.2:latest`
- `LLM_TEMPERATURE=0.2`

Set `AI_LLM_ENABLED=true` only when Ollama is running. AWS Bedrock is not enabled because a verified compatible deployment-specific starter and credentials were not supplied.

## REST APIs

- `GET /api/v1/investigations/{ticketId}`
- `POST /api/v1/investigations/{ticketId}/analyze`
- `GET /actuator/health`

The manual endpoint rejects another received/processing investigation for the latest ticket. It cannot retrieve Ticket Service details directly; it submits ticketId-based development analysis according to the cross-service contract.

## Configuration

Port `8083`; database `ai_db`.

Environment variables:

- `DB_USERNAME`, `DB_PASSWORD`
- `KAFKA_BOOTSTRAP_SERVERS=localhost:9092`
- `KNOWLEDGE_BASE_URL=http://localhost:8082`
- `KNOWLEDGE_TOP_K=5`
- `KNOWLEDGE_CONNECT_TIMEOUT_MS=3000`
- `KNOWLEDGE_RESPONSE_TIMEOUT_MS=10000`
- `AI_LLM_ENABLED=false`
- `OLLAMA_BASE_URL=http://localhost:11434`
- `OLLAMA_CHAT_MODEL=llama3.2:latest`
- `LLM_TEMPERATURE=0.2`

## Flyway database

`ai_db.investigation` contains ticketId, unique eventId, summary, JSONB result, processing status, failure reason and UTC timestamps.

## Local execution

```powershell
cd investigator
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

Import `investigator` as a Maven project in Eclipse and run `com.ai.assistant.AiAssistantApplication`.

## Tests

JUnit, Mockito and Testcontainers cover prompt constraints, provider-not-configured behavior and optional PostgreSQL persistence. Testcontainers require Docker.

## Limitations

- Ollama is the default provider; Bedrock/OpenAI are not enabled.
- Manual analysis cannot retrieve Ticket details without a Ticket Service API contract.
- Database/Kafka writes are not exactly once.
- LLM output requires human review.
