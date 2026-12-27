# Development Status

| Phase | Status | Notes |
|---|---|---|
| Architecture and environment | COMPLETED | Java 21, Docker verified; Maven wrapper; Ollama unavailable in baseline |
| Backend setup | COMPLETED | Spring Boot 3.5.7 container is running; PostgreSQL connection, Flyway migration, health/API routes verified |
| Local model integration | BLOCKED | Ollama endpoint is unreachable; only 0.66 GB host RAM was free during verification (7.68 GB total, Docker limit ~4.8 GB), insufficient headroom to safely load local models |
| Database integration | COMPLETED | PostgreSQL container healthy and backend-connected; Flyway schema validated |
| PDF ingestion | COMPLETED | Validation, page extraction, password/scanned PDF detection |
| Chunking and embedding | IN PROGRESS | Configurable whitespace-word budget; embedding path requires a reachable Ollama model |
| Vector storage | COMPLETED | Qdrant REST create/upsert/filter/search/delete smoke test passed; collection creation is idempotent |
| Retrieval and generation | IN PROGRESS | Qdrant API is reachable from backend container and REST smoke search works; real embeddings/generation await Ollama |
| Citation validation | IN PROGRESS | Metadata-derived citations; exact PDF passage verification remains |
| Evaluation engine | IN PROGRESS | 25-question template and API shape; no fake measured metrics |
| Experiments | NOT STARTED | Requires live services and models |
| University analytics | COMPLETED | 25 institutions returned by API; missing-data-safe scoring script |
| Frontend | COMPLETED | Container running; all six SPA routes return HTTP 200 |
| Docker | COMPLETED | All four images/services running; PostgreSQL/Qdrant healthy; Compose network verified |
| Testing | COMPLETED | Backend 5 tests passing including a 41-page PDF; frontend production build passing |
| Documentation | COMPLETED | README and architecture notes |
