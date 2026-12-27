# RAG Pipeline

Upload → extension, content and size validation → PDFBox extraction → text normalization → fixed/structure-aware word-budget chunking → BGE-M3 embedding → Qdrant storage → question embedding → filtered retrieval → thresholding → prompt grounding → Ollama generation → metadata-based citation assembly → abstention if evidence is absent.

The current splitter counts whitespace-delimited words because no model-specific tokenizer is configured. It does not claim exact 500-token boundaries; use an embedding/generation-model tokenizer for a strict token budget.
