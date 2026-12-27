package com.rag.assistant.service;

import com.rag.assistant.dto.DocumentResponse;
import com.rag.assistant.entity.Document;
import com.rag.assistant.exception.ApiException;
import com.rag.assistant.repository.DocumentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DocumentService {
    private final DocumentRepository repository;
    public DocumentService(DocumentRepository repository){this.repository=repository;}
    public DocumentResponse toResponse(Document d) {
        return new DocumentResponse(d.getId(),d.getFilename(),d.getTotalPages(),d.getFileSize(),
            d.getIngestionStatus(),d.getProgress(),d.getErrorMessage(),d.getUploadedAt());
    }
    public Document require(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Document not found"));
    }
    public List<DocumentResponse> list(){return repository.findAll().stream().map(this::toResponse).toList();}
}
