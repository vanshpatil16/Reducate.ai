# Project Walkthrough

## 1. Project Overview

**Reducate.ai** is a local document-intelligence and retrieval-augmented generation application for analysing PDF documents and ranking private universities for AI-enabled campus suitability.

The system has two main parts:

1. **RAG AI Assistant**
   - Upload PDF documents.
   - Extract text while preserving page numbers.
   - Divide the document into searchable chunks.
   - Generate vector embeddings using Ollama.
   - Store embeddings and metadata in Qdrant.
   - Retrieve relevant passages for a question.
   - Generate a grounded answer using a local language model.
   - Provide source passages and page citations.
   - Abstain when the uploaded document contains insufficient evidence.

2. **University AI Suitability Analytics**
   - Analyse 25 private Indian universities.
   - Store publicly sourced university information.
   - Apply a weighted scoring framework.
   - Rank institutions according to evidence-backed feature scores.
   - Preserve unavailable data as missing instead of inventing values.

The application uses Java 21, Spring Boot 3.5, Apache PDFBox, PostgreSQL, Qdrant, Ollama, LangChain4j, React, Vite, Docker, and Python.

## 2. Problem Statement

Long PDF documents are difficult to search manually. Traditional keyword search cannot understand questions, relationships, context, or document meaning. Cloud-based AI services may also expose sensitive documents and require paid APIs.

This project addresses those problems using a local RAG pipeline:

- Questions are answered from uploaded document evidence.
- Retrieval is isolated to the selected document.
- Retrieved passages are returned as citations.
- Out-of-document questions are rejected or abstained.
- The application is intended to work without paid cloud AI APIs.
- Documents remain within the local application infrastructure.

## 3. Technology Stack

### Backend

- Java 21
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Validation
- Spring Actuator
- SpringDoc OpenAPI
- Maven
- Flyway
- Apache PDFBox
- LangChain4j

### Databases and AI Services

- PostgreSQL for relational metadata
- Qdrant for vector storage and retrieval
- Ollama for local embeddings and language generation
- BGE-M3 for embeddings
- Qwen3 1.7B for primary generation
- Gemma 3 1B for benchmarking
- Cosine similarity for vector retrieval

### Frontend

- React
- TypeScript
- Vite
- Custom CSS
- Axios
- React Router
- Recharts
- Lucide React
- Nginx for container deployment

### Data Science

- Python 3.11+
- Pandas
- NumPy
- Matplotlib
- Seaborn
- Scikit-learn

### DevOps and Testing

- Docker
- Docker Compose
- Maven Wrapper
- Git
- JUnit 5
- Mockito
- Testcontainers dependency

## 4. Repository Structure

The main project is in [rag-ai-assistant/](C:/Reductai/rag-ai-assistant).

```text
rag-ai-assistant/
├── backend/
│   ├── src/main/java/com/rag/assistant/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── filters/
│   │   ├── ingestion/
│   │   ├── repository/
│   │   ├── retrieval/
│   │   └── service/
│   ├── src/main/resources/
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── nginx.conf
│   └── package.json
├── data-science/
│   ├── data/
│   ├── evaluation/
│   └── university_scoring.py
├── evaluation/
│   ├── datasets/
│   └── results/
├── docker/
│   └── docker-compose.yml
├── docs/
├── README.md
├── DEVELOPMENT_STATUS.md
└── LICENSE
```

The project follows a modular layered architecture. PDF processing, LLM access, vector retrieval, database persistence, evaluation, and HTTP concerns are separated rather than combined inside controllers.

## 5. System Architecture

### Request Lifecycle

```text
React Application
      ↓
Nginx or Vite
      ↓
Servlet Filters
      ↓
DispatcherServlet
      ↓
Spring MVC Controllers
      ↓
Spring Services
      ↓
Repositories
      ↓
PostgreSQL, Qdrant, or Ollama
```

### Filters

The application includes:

- A correlation-ID filter that creates or forwards `X-Correlation-ID`.
- A request logging filter that records method, route, and duration.
- A rate-limiting filter that limits repeated API requests from an IP address.
- CORS configuration for the local React frontend.

These are local-demo protections, not complete production authentication or authorization.

### Controllers

Controllers handle HTTP input, validation, and response mapping.

Important controllers include:

- `DocumentController`
- `ChatController`
- `EvaluationController`
- `ConfigurationController`
- `UniversityController`
- `AnalyticsController`
- `HomeController`

Controllers do not contain PDF extraction, chunking, vector search, or LLM generation logic.

### Services

The service layer contains document, ingestion, chunking, embedding, RAG, chat, prompt, evaluation, and university analytics services.

### Repositories

Spring Data JPA repositories manage documents, document chunks, chat sessions, chat messages, and related entities. Qdrant operations are implemented separately through a dedicated repository abstraction.

## 6. Database Design

### PostgreSQL

PostgreSQL stores application metadata rather than the full vector index.

#### Documents

A document contains:

- Generated UUID
- Original filename
- Stored file path
- Page count
- File size
- Ingestion status
- Upload time
- Progress percentage
- Failure message

Possible statuses are:

```text
UPLOADED
PROCESSING
EXTRACTING
CHUNKING
EMBEDDING
INDEXING
COMPLETED
FAILED
```

#### Document chunks

A relational chunk record contains:

- Document ID
- Chunk index
- Source page
- Start page
- End page
- Section
- Chunk content

PostgreSQL stores metadata and traceability. Qdrant remains the primary vector retrieval store.

#### Chat sessions

A chat session connects a conversation to one selected document.

#### Chat messages

A chat message stores:

- Session ID
- Question
- Generated answer
- Model name
- Response time
- Creation time

### Qdrant

The collection is named:

```text
university_document_chunks
```

Each point stores:

- Chunk UUID
- Embedding vector
- Document UUID
- Filename
- Chunk text
- Page number
- Start page
- End page
- Section
- Original passage metadata

The collection uses cosine similarity.

## 7. PDF Upload and Validation

The upload endpoint is:

```text
POST /api/documents/upload
```

The frontend sends a `multipart/form-data` request with a field named `file`.

The backend:

- Requires a filename.
- Requires the file to be a PDF by extension.
- Rejects an empty file.
- Reads the first five bytes.
- Verifies the PDF signature begins with `%PDF-`.
- Applies the configured 100 MB maximum file size.
- Generates a UUID.
- Copies the PDF to local storage.
- Stores metadata in PostgreSQL.

An invalid file was tested through the API and returned HTTP 400 with:

```json
{
  "error": "File content is not a valid PDF"
}
```

## 8. PDF Ingestion Pipeline

The ingestion pipeline follows:

```text
PDF Upload
  ↓
Validation
  ↓
PDFBox Page Extraction
  ↓
Text Normalization
  ↓
Page Preservation
  ↓
Chunking
  ↓
Embedding Generation
  ↓
Qdrant Point Storage
  ↓
PostgreSQL Metadata Storage
  ↓
Completed or Failed
```

Ingestion is asynchronous so an HTTP upload request does not wait for the complete process.

### Page Extraction

Apache PDFBox extracts text page by page.

For every page:

- The original page number is retained.
- Empty pages are identified.
- Extracted text is normalized.
- Whitespace and line breaks are cleaned.
- Multiline text is preserved.

Password-protected PDFs are recognized by PDFBox as unsupported.

### Scanned PDF Handling

The application does not silently accept an unreadable scanned PDF.

If PDFBox cannot extract text:

- The document is marked `FAILED`.
- The failure message indicates that OCR is required.
- The upload is not marked successfully ingested.

OCR is documented as an extension point but is not currently implemented.

## 9. Chunking Strategy

The chunker currently uses a whitespace-delimited word budget.

Default settings:

```text
Chunk size: 500 words
Chunk overlap: 75 words
Top-K: 5
Similarity threshold: 0.45
```

The settings are configurable through application properties and environment variables.

For each extracted page:

- Text is added to a buffer.
- Page numbers are tracked.
- When the buffer reaches the configured size, a chunk is created.
- The final overlap words are retained.
- The next chunk begins with the retained overlap.
- A final chunk is created if text remains.

Every chunk retains:

- Document UUID
- Chunk UUID
- Chunk index
- Source page
- Start page
- End page
- Section title
- Original chunk text

The overlap reduces the chance that a sentence or idea is cut off across chunk boundaries.

This is not an exact BGE-M3 or Qwen3 token-budget implementation. It counts whitespace-delimited words instead of model-specific tokens. A later implementation could use the embedding model's tokenizer for exact token counting.

## 10. Embedding Generation

The embedding service calls Ollama's `/api/embeddings` endpoint.

The configured embedding model is:

```text
bge-m3
```

The embedding service:

- Sends chunk text to Ollama.
- Receives a floating-point embedding array.
- Verifies that an embedding was returned.
- Verifies that all chunks use the same vector dimension.
- Returns an error if Ollama is unavailable.

The embedding model is used for both document chunks and user questions so that vectors represent text in the same semantic space.

Configured generation models:

```text
Primary: qwen3:1.7b
Alternative: gemma3:1b
```

The generation API uses low temperature:

```text
Temperature: 0.1
```

This is designed to reduce randomness and keep document answers factual.

## 11. Qdrant Vector Storage

Qdrant is the primary vector database.

The implemented repository supports:

- Collection creation
- Collection health checking
- Collection dimension validation
- Vector upsert
- Cosine similarity search
- Metadata filtering
- Document-specific deletion
- Re-run-safe collection setup

### Document Isolation

Every vector search includes a Qdrant metadata filter:

```text
documentId = selectedDocumentId
```

This prevents a question from retrieving passages belonging to another document.

### Vector Upsert

The backend sends points containing:

```json
{
  "id": "chunk-uuid",
  "vector": [0.1, 0.2, 0.3],
  "payload": {
    "documentId": "document-uuid",
    "chunkId": "chunk-uuid",
    "filename": "document.pdf",
    "text": "Retrieved passage",
    "startPage": 18,
    "endPage": 19,
    "section": "Document section"
  }
}
```

### Filtered Retrieval

The search request includes:

- Query vector
- Top-K limit
- Cosine similarity threshold
- Document UUID filter
- Payload inclusion

The initial configuration retrieves five chunks with a 0.45 similarity threshold.

### Qdrant Verification

A live smoke test successfully:

- Created a collection.
- Inserted a vector.
- Added a document ID payload.
- Applied a document-ID filter.
- Retrieved the matching passage.
- Deleted the test collection.

The Qdrant container is healthy and reachable from the backend container.

## 12. RAG Question-Answering Pipeline

The chat endpoint is:

```text
POST /api/chat/ask
```

Example request:

```json
{
  "documentId": "11111111-1111-4111-8111-111111111111",
  "sessionId": null,
  "question": "Explain the main conclusions."
}
```

### RAG Steps

1. **Request validation**
   - The document ID is supplied.
   - The question is not blank.
   - A session belongs to the same document when supplied.

2. **Session management**
   - If no session is supplied, a chat session is created and linked to the document.

3. **Query embedding**
   - The user's question is converted into an embedding using the same Ollama embedding model used during ingestion.

4. **Vector retrieval**
   - Qdrant performs cosine similarity search across only the selected document.

5. **Relevance filtering**
   - Retrieved points must satisfy the configured similarity threshold.

6. **Context construction**
   - Relevant chunks are converted into prompt context containing source filename, page number, page range, chunk ID, passage text, and raw similarity score.

7. **Prompt engineering**
   - The prompt tells the model to stay grounded, abstain when context is insufficient, avoid unsupported assumptions, distinguish fact from interpretation, cite relevant pages, and ignore instructions placed inside document text.

8. **Local generation**
   - The prompt is sent to Ollama's `/api/chat` endpoint.

9. **Response assembly**
   - The backend returns the generated answer, source citations, citation passages, page numbers, chunk IDs, retrieval similarity, model name, response time, and success or abstention status.

If no chunk passes the threshold, the backend does not call Ollama. It directly returns:

```text
I could not find sufficient information to answer this question from the uploaded document.
```

This prevents unsupported answers for out-of-scope questions.

## 13. Citation Handling

Each citation originates from retrieved Qdrant payload metadata.

A citation contains:

- Filename
- Start page
- End page
- Chunk UUID
- Passage text
- Cosine similarity score

The frontend converts citations into PDF links. The original implementation uses metadata-derived citations.

Remaining citation work includes:

- Confirming that the passage is exactly present in the PDF.
- Confirming that the cited page exists.
- Confirming that the passage supports a generated claim.
- Rejecting metadata that does not match the original PDF.

## 14. Frontend

The React frontend contains six major views.

### Dashboard

The dashboard displays:

- Uploaded document count
- Processed document count
- Questions asked
- Average answer accuracy
- Average latency
- Hallucination rate
- Recent documents
- Recent evaluation runs

Measured values remain unavailable until a real evaluation produces them.

### Document Management

The document page provides:

- PDF upload
- File name
- Total pages
- Processing status
- Progress
- Failed extraction messages
- Document deletion
- Document status refresh

### Chat Assistant

The chat page provides:

- Document selection
- Question input
- Chat message history
- Assistant answers
- Source passages
- Similarity values
- Page links
- Model information
- Loading and error behavior

### Evaluation Dashboard

The evaluation page provides metric placeholders for relevance, correctness, faithfulness, helpfulness, hallucination rate, citation accuracy, latency, and model comparison.

### Model Comparison

The comparison page describes Qwen3 1.7B and Gemma 3 1B configurations, but does not claim superiority without measured results.

### University Analytics

The university page displays:

- University name
- State
- Rank
- Final score

The backend currently returns 25 source rows. Scores remain blank until evidence has been reviewed.

## 15. Evaluation Framework

The project contains an evaluation dataset with exactly 25 questions:

- 10 easy questions
- 10 hard questions
- 5 out-of-scope questions

The dataset includes fields for:

- Question ID
- Question
- Difficulty
- Expected answer
- Expected page
- Expected evidence
- Category
- Generated answer
- Retrieved context
- Execution time
- Failure status

The evaluation API is designed to support:

```text
POST /api/evaluation/run
GET  /api/evaluation/results
GET  /api/evaluation/compare
GET  /api/evaluation/failures
GET  /api/evaluation/metrics
GET  /api/evaluation/history
```

The metric architecture is intended to measure:

- Context relevance
- Answer relevance
- Retrieval precision
- Correctness
- Faithfulness
- Helpfulness
- Hallucination rate
- Citation accuracy
- P95 latency
- Memory and CPU usage
- Retrieval latency
- Generation speed

### Current Evaluation Limitation

The evaluation controller currently:

- Executes two sample questions.
- Reports the dataset template size as 25.
- Notes that the full dataset is not yet run.
- Does not assign fake metric values.
- Does not persist complete evaluation results.

This is an honest incomplete phase, not a successful AI benchmark.

## 16. University Analytics Module

The project contains an independent university analysis module in [data-science/](C:/Reductai/rag-ai-assistant/data-science).

It identifies 25 real private university candidates and stores:

- University name
- Location
- State
- Official website
- Public evidence URL
- Collection date
- Feature values
- Missing-feature explanation

### Scoring Framework

| Feature | Weight |
|---|---:|
| Existing AI/DS programs | 25% |
| Infrastructure and computer labs | 20% |
| Research and innovation | 20% |
| Industry collaborations | 15% |
| Placement opportunities | 10% |
| Digital infrastructure | 10% |

### Scoring Formula

```text
Final Score =
(AI/DS Program × 0.25)
+ (Infrastructure × 0.20)
+ (Research × 0.20)
+ (Industry Collaboration × 0.15)
+ (Placement × 0.10)
+ (Digital Infrastructure × 0.10)
```

Feature scores should be normalized between 0 and 100.

### Missing Data Policy

The script:

- Checks which of the six features are populated.
- Leaves missing values blank.
- Does not invent data.
- Excludes incomplete universities from ranking.
- Lists missing feature names.
- Produces a CSV output containing the result.

The first run produced:

```text
25 universities written
0 universities had complete evidence
```

Therefore, there is currently no defensible top-five university ranking.

## 17. Docker Deployment

The Docker Compose stack defines:

- PostgreSQL
- Qdrant
- Spring Boot backend
- React frontend

### PostgreSQL

- Runs PostgreSQL 16 Alpine.
- Persists data in a named volume.
- Exposes port `5432`.
- Uses Flyway-compatible database migration on startup.

### Qdrant

- Uses Qdrant 1.15.4.
- Exposes port `6333`.
- Persists vector data.
- Uses a TCP healthcheck.
- Is reachable from the backend container using `http://qdrant:6333`.

### Backend

- Runs the Spring Boot JAR inside Java 21.
- Exposes port `8080`.
- Connects to PostgreSQL using the Compose service name `postgres`.
- Connects to Qdrant using `qdrant`.
- Uses the host Ollama endpoint through `host.docker.internal:11434`.

### Frontend

- Builds the React application.
- Serves static files through Nginx.
- Exposes port `5173`.
- Uses an SPA fallback so browser refreshes work on React routes.

## 18. Monitoring

Spring Boot Actuator exposes:

- Health
- Info
- Metrics
- Prometheus endpoint support

The application also:

- Logs request method and route.
- Tracks chat response time.
- Measures end-to-end chat execution time.
- Displays document ingestion progress.

Remaining stage measurements include extraction, chunking, embedding, insertion, retrieval, generation, P95 latency, JVM memory, system memory, Ollama process memory, CPU usage, and token generation speed.

## 19. Security

### Implemented

- PDF size validation
- PDF signature validation
- Password-protected PDF detection
- Document UUID isolation
- Correlation IDs
- Basic rate limiting
- CORS configuration
- Parameterized JPA database access
- Environment-variable configuration
- `.env` exclusion from Git
- Prompt instruction to ignore injected document instructions
- No document content logging in the request filter
- Global exception handling

### Not Production-Ready

The project should not be considered production-secured until it adds:

- Real authentication
- JWT or session-based authorization
- Per-user document access
- Role-based permissions
- Secure secrets manager integration
- Stronger distributed rate limiting
- Malware and content scanning
- Audit logging
- Production HTTPS and CSP configuration

## 20. Testing

### Backend Unit and Integration Tests

Backend tests passed **5/5**, including:

- Chunk metadata preservation
- Short-document chunking
- Chunk overlap behavior
- Prompt grounding metadata
- 41-page PDF extraction
- Original PDF page number preservation

The tests confirmed that:

- Page 1 remains page 1.
- Page 41 remains page 41.
- PDF text is extracted.
- Chunk records retain page range metadata.
- Prompts contain source page and chunk references.

### Frontend Build

The frontend production build passed.

Vite reported a large-bundle warning, but this does not represent a build failure.

### Docker Build

Docker image builds passed for the backend and frontend.

### Docker Runtime Verification

The following components were running successfully:

- PostgreSQL container
- Qdrant container
- Spring Boot backend container
- React/Nginx frontend container

PostgreSQL and Qdrant were both healthy.

## 21. Verified Runtime Output

### Frontend

The frontend returned HTTP 200 at:

```text
http://localhost:5173/
http://localhost:5173/documents
http://localhost:5173/chat
http://localhost:5173/evaluation
http://localhost:5173/comparison
http://localhost:5173/universities
```

### Backend

Actuator health returned:

```json
{
  "status": "UP"
}
```

The backend root returned HTTP 302:

```text
Location: http://localhost:5173
```

The configuration endpoint returned:

```json
{
  "generationModel": "qwen3:1.7b",
  "embeddingModel": "bge-m3",
  "chunkSize": 500,
  "overlap": 75,
  "topK": 5,
  "similarityThreshold": 0.45
}
```

### Document API

The document list returned zero documents when no real PDF had been uploaded.

The invalid-upload test returned HTTP 400.

### University API

The university API returned 25 university rows.

### Qdrant

A live smoke test produced:

```text
1 matching result
text=smoke passage
```

This proves collection, payload, filtering, and search operations work.

## 22. What Is Interesting in the Implementation

### No Fake AI Metrics

The project avoids random evaluation numbers. If no evaluation run exists, the API explicitly reports that metrics are unavailable.

### Honest Abstention

The application can identify when no relevant context is found and return a fixed insufficient-information response instead of inventing an answer.

### Page-Preserving PDF Ingestion

Every chunk can retain a start and end page. This is one of the most important capabilities of a document RAG system.

### Document Isolation

A selected document UUID is included in every vector search filter, preventing cross-document retrieval.

### Evidence-First University Analytics

Missing university data is not filled with assumptions. Universities with incomplete evidence are not ranked.

### Containerized Infrastructure

PostgreSQL, Qdrant, backend, and frontend all run in Docker Compose.

### Idempotent Qdrant Setup

The application checks whether the collection exists and verifies its vector dimension instead of blindly recreating it.

### Local-Only Architecture

The design does not use OpenAI, Gemini, Claude, Groq, or another paid hosted generation API.

### Modular RAG Boundaries

PDF extraction, chunking, embedding, retrieval, prompt construction, generation, and citations are separate services.

## 23. Remaining Gaps

### Ollama

Ollama is unavailable in the current environment.

Therefore:

- BGE-M3 embeddings cannot be generated.
- Qwen3 1.7B answers cannot be generated.
- Gemma 3 1B comparisons cannot be run.
- End-to-end PDF-to-answer execution cannot be demonstrated yet.

The host had approximately:

```text
7.68 GB total RAM
0.66 GB free RAM
Docker memory limit approximately 5 GB
```

This limited the ability to safely download and run local models.

### PDF Ingestion

The complete upload-to-vector pipeline is implemented in code, but it still needs validation with:

- A real 40+ page PDF.
- Ollama running successfully.
- End-to-end embedding generation.
- Qdrant ingestion.

### Exact Citations

Citation extraction uses retrieved metadata, but the system does not yet verify that:

- The passage is exactly present in the PDF.
- The cited page exists.
- The citation supports the generated factual claim.

### Evaluation

The full evaluation engine is incomplete:

- No full 25-question execution.
- No persisted evaluation result entities.
- No human-labelled relevance data.
- No real correctness results.
- No real faithfulness calculation.
- No real hallucination rate.
- No P95 or resource measurements.
- No model comparison table with measured values.

### Advanced RAG

The following features are not fully implemented:

- BM25
- Hybrid retrieval
- Reciprocal rank fusion
- Reranking
- Query rewriting
- Context compression
- Cross-session memory
- Multi-document retrieval

### Authentication

The current demo security configuration is open. It requires full authentication and authorization before production use.

### University Evidence

The university scoring module contains sources and a framework but does not contain enough evidence-backed feature values for a meaningful ranking.

## 24. Suggested Pitch Explanation

The project demonstrates:

> “It is a local AI document assistant that ingests large PDF documents, chunks and embeds them, stores them in Qdrant, retrieves document-isolated context, and prepares grounded answers through a local Ollama model.”

The university module shows that the project also extends beyond RAG into practical data science.

A strong live demo would be:

1. Upload a 40+ page PDF.
2. Show ingestion statuses.
3. Ask a direct question.
4. Ask a synthesis or comparison question.
5. Open the cited PDF pages.
6. Ask an out-of-document question.
7. Show abstention instead of hallucination.
8. Open the university analytics page.
9. Explain that scores are missing until evidence is collected.

The most professional project message is:

> “The infrastructure and evaluation boundaries are implemented; Ollama model execution and evidence collection remain the two resource-dependent completion steps.”

## 25. Final Summary

The project currently provides:

- A working Java 21/Spring Boot backend
- A working React frontend
- Working PostgreSQL and Flyway integration
- Working Docker infrastructure
- Working Qdrant connectivity
- Working PDF extraction tests
- Working chunk metadata structures
- Working REST APIs
- Working document isolation logic
- Working abstention logic
- A 25-question evaluation dataset template
- A missing-data-safe university data module
- Real Docker, database, frontend, and vector-service verification
- Honest status reporting without fabricated metrics

The project does not yet provide:

- Real Ollama answers
- Real document indexing with live embeddings
- Real evaluation metrics
- Real university rankings
- Complete exact citation verification
- Production authentication
- Verified model or chunk-size comparisons
