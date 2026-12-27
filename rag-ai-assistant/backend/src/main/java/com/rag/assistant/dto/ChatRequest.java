package com.rag.assistant.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public record ChatRequest(@NotNull UUID documentId, UUID sessionId,
                          @NotBlank(message="Question is required") String question) {}
