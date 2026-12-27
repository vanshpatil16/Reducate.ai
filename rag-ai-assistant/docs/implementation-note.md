# One-Page Implementation Note

## Tools
Java 21, Spring Boot, Maven, PostgreSQL, Apache PDFBox, Ollama, LangChain4j, Qdrant, React, Vite, Docker and Python 3.

## Major decisions
- PostgreSQL holds metadata and Qdrant holds vectors.
- REST adapters are explicit around Ollama and Qdrant for visible error handling.
- Chunking preserves page ranges and uses configured chunk/overlap values.
- Unavailable evidence triggers abstention rather than fabricated answers.
- University feature values remain blank until public evidence is collected.

## Challenges
The available environment started without Maven, Ollama and Docker Desktop. Maven wrapper and dependencies were configured, Docker Desktop was started, PostgreSQL and Qdrant were started, and the Ollama installer was initiated. Live model measurements depend on the local Ollama download and sufficient memory.

## Week one
1. Run live ingestion on a 40+ page PDF.
2. Execute the 25-question human-reviewed dataset.
3. Add model and chunk-size experiments.
4. Complete citation passage verification.
5. Publish measured results and evidence-backed university scores.
