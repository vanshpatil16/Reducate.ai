# RAG Pipeline

Upload → extension and size validation → PDFBox extraction → cleaning → fixed/structure-aware chunking → BGE-M3 embedding → Qdrant storage → question embedding → filtered retrieval → thresholding → prompt grounding → Ollama generation → metadata-based citation assembly → abstention if evidence is absent.
