# Development Status

| Phase | Status | Notes |
|---|---|---|
| Architecture and environment | COMPLETED | Java 21, Docker verified; Maven wrapper; Ollama unavailable in baseline |
| Backend setup | COMPLETED | Spring Boot 3.5.7, PostgreSQL, JPA, Flyway, Security, Actuator |
| Local model integration | BLOCKED | Official Ollama installer stalled and no executable/service was verified |
| Database integration | COMPLETED | Flyway, documents, chunks, chat schema |
| PDF ingestion | COMPLETED | Validation, page extraction, password/scanned PDF detection |
| Chunking and embedding | COMPLETED | Configurable token-ish 4-char approximation; Ollama BGE-M3 |
| Vector storage | COMPLETED | Qdrant REST implementation with document filter |
| Retrieval and generation | COMPLETED | Dense top-K, grounded prompt, abstention |
| Citation validation | IN PROGRESS | Metadata-derived citations; exact PDF passage verification remains |
| Evaluation engine | IN PROGRESS | 25-question template and API shape; no fake measured metrics |
| Experiments | NOT STARTED | Requires live services and models |
| University analytics | COMPLETED | 25 institutions, sources, missing-data-safe scoring script |
| Frontend | COMPLETED | Six responsive routes |
| Docker | IN PROGRESS | PostgreSQL/Qdrant started successfully; full backend/frontend compose build remains |
| Testing | COMPLETED | Backend 4 tests passing; frontend production build passing |
| Documentation | COMPLETED | README and architecture notes |
