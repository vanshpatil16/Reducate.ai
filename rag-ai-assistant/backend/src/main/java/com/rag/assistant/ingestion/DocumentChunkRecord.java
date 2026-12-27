package com.rag.assistant.ingestion;
import java.util.UUID;
public record DocumentChunkRecord(UUID id, int chunkIndex, int startPage, int endPage,
                                  String section, String text) {}
