# Three-Minute Demo and Pitch Outline

## 0:00-0:25 - Problem
University and enterprise PDFs are difficult to search consistently. Answers can lack page evidence and teams cannot verify whether generated text is grounded.

## 0:25-0:55 - Solution
Introduce the local RAG assistant: PDF extraction, page-preserving chunks, BGE-M3 embeddings, Qdrant retrieval, and Qwen/Gemma local generation.

## 0:55-2:10 - Live demo
1. Upload a 40+ page PDF.
2. Show ingestion progress and completed page count.
3. Ask a direct question and a difficult synthesis question.
4. Open source citations on exact PDF pages.
5. Ask an out-of-scope question and demonstrate abstention.

## 2:10-2:35 - Privacy
No paid generation API is used. Ollama runs locally and documents remain in local PostgreSQL/Qdrant storage.

## 2:35-3:00 - Benefit
Explain auditable answers, measurable evaluation, model/configuration comparison, and the 25-university campus suitability analysis.
