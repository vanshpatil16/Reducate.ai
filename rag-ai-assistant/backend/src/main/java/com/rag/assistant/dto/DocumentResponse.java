package com.rag.assistant.dto;
import com.rag.assistant.entity.IngestionStatus;
import java.time.Instant;
import java.util.UUID;
public record DocumentResponse(UUID id, String filename, Integer totalPages, long fileSize,
                               IngestionStatus status, int progress, String errorMessage, Instant uploadedAt) {}
