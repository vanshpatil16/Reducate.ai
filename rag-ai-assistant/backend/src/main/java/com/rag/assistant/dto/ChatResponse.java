package com.rag.assistant.dto;
import java.util.List;
public record ChatResponse(String answer, List<SourceCitation> sources, String status,
                           String model, long responseTimeMs) {}
