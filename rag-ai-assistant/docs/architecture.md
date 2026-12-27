# Architecture

The request lifecycle is React → Spring Security filters → DispatcherServlet → controllers → services → repositories → Ollama/Qdrant/PostgreSQL. Spring Boot remains the orchestration layer; LangChain4j dependencies provide integration compatibility and the HTTP adapters keep Ollama/Qdrant failures visible.

## Alternatives
- Qdrant REST was chosen for predictable Windows/Docker behavior. The LangChain4j Qdrant integration is retained as a dependency-compatible integration boundary.
- PostgreSQL stores operational metadata; Qdrant owns vectors and payload text.
- PDF text extraction precedes OCR. OCR is deliberately not silently substituted.
