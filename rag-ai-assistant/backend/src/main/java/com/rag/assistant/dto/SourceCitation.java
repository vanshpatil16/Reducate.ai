package com.rag.assistant.dto;
public record SourceCitation(String document, int page, int startPage, int endPage,
                             String chunkId, String passage, double similarity) {}
