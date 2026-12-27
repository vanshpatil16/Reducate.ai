# Reducate.ai Local RAG & University Analytics

A production-style local document intelligence assistant built with Java 21, Spring Boot 3.5, LangChain4j, Ollama, Qdrant, PostgreSQL, Apache PDFBox, React, Vite and a Python data-science module.

## Features
- PDF upload and asynchronous page-preserving ingestion
- Configurable 500-word chunks with 75-word overlap (approximate tokenizer-free budget)
- Local BGE-M3 embeddings and Qwen/Gemma local generation
- Qdrant dense retrieval with document-level metadata isolation
- Grounded answers with exact chunk and page citations
- Out-of-scope abstention
- React dashboard, document management, chat and comparison views
- Reproducible 25-question evaluation template
- Evidence-first 25-university data template

## Prerequisites
- Windows 10/11, macOS or Linux
- Java 21
- Docker Desktop
- Node.js 22+
- Python 3.11+
- Ollama

## First run
```powershell
ollama pull bge-m3
ollama pull qwen3:1.7b
ollama pull gemma3:1b
docker compose -f docker/docker-compose.yml up -d postgres qdrant
cd backend
java -Dmaven.multiModuleProjectDirectory=.. -classpath .mvn/wrapper/maven-wrapper.jar org.apache.maven.wrapper.MavenWrapperMain spring-boot:run
cd ../frontend
npm install
npm run dev
```
Open `http://localhost:5173` (or `http://localhost:8080`, which redirects there), upload a PDF, wait for `COMPLETED`, then open Chat.

## Ollama
Native Windows Ollama: `http://localhost:11434`. Docker backend: `http://host.docker.internal:11434`.

## API
- `POST /api/documents/upload`
- `GET /api/documents`
- `GET /api/documents/{id}`
- `GET /api/documents/{id}/file`
- `DELETE /api/documents/{id}`
- `POST /api/chat/ask`
- `POST /api/evaluation/run`
- `GET /api/evaluation/results|compare|failures|metrics|history`
- `GET /api/universities`
- `GET /api/analytics/dashboard`
- `GET /api/configuration`

## Evaluation
The supplied CSV contains exactly 25 questions: 10 easy, 10 hard and 5 out-of-scope. It is a review template. Reference answers must be human-reviewed against each uploaded PDF; the application deliberately reports no fake accuracy.

## University analytics
The module contains 25 real private universities with official public source URLs and collection dates. Feature fields intentionally remain blank until evidence is collected. Missing features are reported, excluded from ranking, and never replaced with arbitrary scores.

```powershell
cd data-science
python university_scoring.py
```

## Docker
```powershell
docker compose -f docker/docker-compose.yml up --build
```

## Limitations
- Ollama and at least 8 GB RAM are recommended.
- Scanned PDFs require OCR; the ingestion pipeline aborts when no extractable text exists.
- Hybrid/BM25 and reranking are configuration extensions, not enabled by default.
- Authentication is open for local demo use and must be hardened before deployment.
