package com.rag.assistant.controller;

import com.rag.assistant.dto.DocumentResponse;
import com.rag.assistant.entity.Document;
import com.rag.assistant.service.*;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController @RequestMapping("/api/documents")
public class DocumentController {
    private final IngestionService ingestion;
    private final DocumentService documents;
    public DocumentController(IngestionService i,DocumentService d){this.ingestion=i;this.documents=d;}
    @PostMapping(value="/upload",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(@RequestParam("file") MultipartFile file) throws Exception {
        if(file.getSize()>100L*1024*1024) throw new IllegalArgumentException("File exceeds 100 MB");
        Document doc=ingestion.upload(file);
        ingestion.ingest(doc.getId());
        return ResponseEntity.accepted().body(documents.toResponse(doc));
    }
    @GetMapping public List<DocumentResponse> list(){return documents.list();}
    @GetMapping("/{id}") public DocumentResponse status(@PathVariable UUID id){return documents.toResponse(documents.require(id));}
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable UUID id) throws Exception {
        ingestion.delete(id);return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> file(@PathVariable UUID id) throws IOException {
        Document doc=documents.require(id);
        Resource resource=new FileSystemResource(Path.of(doc.getFilePath()).toFile());
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=\""+doc.getFilename()+"\"")
            .contentType(MediaType.APPLICATION_PDF).body(resource);
    }
}
