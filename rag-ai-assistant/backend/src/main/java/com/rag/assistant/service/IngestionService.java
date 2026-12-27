package com.rag.assistant.service;

import com.rag.assistant.entity.*;
import com.rag.assistant.ingestion.*;
import com.rag.assistant.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.*;

@Service
public class IngestionService {
    private final DocumentRepository documents;
    private final DocumentChunkRepository chunks;
    private final PdfExtractor extractor;
    private final ChunkingService chunking;
    private final EmbeddingService embeddings;
    private final QdrantRepository qdrant;
    @Value("${rag.storage-directory:./storage}") private String storageDirectory;

    public IngestionService(DocumentRepository documents,DocumentChunkRepository chunks,PdfExtractor extractor,
                            ChunkingService chunking,EmbeddingService embeddings,QdrantRepository qdrant){
        this.documents=documents;this.chunks=chunks;this.extractor=extractor;this.chunking=chunking;
        this.embeddings=embeddings;this.qdrant=qdrant;
    }
    public Document upload(MultipartFile file) throws Exception {
        String name=Objects.requireNonNull(file.getOriginalFilename());
        if(!name.toLowerCase(Locale.ROOT).endsWith(".pdf")) throw new IllegalArgumentException("Only PDF files are accepted");
        if(file.isEmpty()) throw new IllegalArgumentException("Empty file");
        byte[] header;
        try(var input=file.getInputStream()) {
            header=input.readNBytes(5);
        }
        if(!new String(header,java.nio.charset.StandardCharsets.US_ASCII).startsWith("%PDF-"))
            throw new IllegalArgumentException("File content is not a valid PDF");
        Path dir=Paths.get(storageDirectory);Files.createDirectories(dir);
        UUID id=UUID.randomUUID();
        Path dest=dir.resolve(id+".pdf");
        Files.copy(file.getInputStream(),dest,StandardCopyOption.REPLACE_EXISTING);
        Document doc=new Document();
        doc.setId(id);doc.setFilename(name);doc.setFilePath(dest.toString());doc.setFileSize(file.getSize());
        doc.setIngestionStatus(IngestionStatus.UPLOADED);
        return documents.save(doc);
    }
    @Async
    @Transactional
    public void ingest(UUID id) {
        Document doc=documents.findById(id).orElseThrow();
        try {
            setStatus(doc,IngestionStatus.PROCESSING,5);
            setStatus(doc,IngestionStatus.EXTRACTING,15);
            List<PageText> pages=extractor.extract(Paths.get(doc.getFilePath()));
            doc.setTotalPages(pages.size());
            long nonEmpty=pages.stream().filter(p -> !p.text().isBlank()).count();
            if(pages.isEmpty()) throw new IllegalArgumentException("PDF has no pages");
            if(nonEmpty==0) throw new IllegalArgumentException("No extractable text found; scanned-PDF OCR is required");
            setStatus(doc,IngestionStatus.CHUNKING,35);
            List<DocumentChunkRecord> records=chunking.chunk(pages);
            setStatus(doc,IngestionStatus.EMBEDDING,55);
            List<Map<String,Object>> points=new ArrayList<>();
            int dimension=0;
            for(DocumentChunkRecord r:records) {
                DocumentChunk c=new DocumentChunk();
                c.setDocument(doc);c.setChunkIndex(r.chunkIndex());c.setPageNumber(r.startPage());
                c.setStartPage(r.startPage());c.setEndPage(r.endPage());c.setSection(r.section());c.setContent(r.text());
                chunks.save(c);
                float[] vector=embeddings.embed(r.text());
                if(dimension==0) dimension=vector.length;
                if(vector.length!=dimension) throw new IllegalStateException("Inconsistent embedding dimensions");
                Map<String,Object> payload=new LinkedHashMap<>();
                payload.put("chunkId",c.getId().toString());payload.put("documentId",doc.getId().toString());
                payload.put("filename",doc.getFilename());payload.put("pageNumber",r.startPage());
                payload.put("startPage",r.startPage());payload.put("endPage",r.endPage());
                payload.put("section",r.section());payload.put("text",r.text());
                points.add(Map.of("id",c.getId().toString(),"vector",vector,"payload",payload));
            }
            setStatus(doc,IngestionStatus.INDEXING,85);
            qdrant.ensureCollection(dimension);
            qdrant.upsert(points);
            setStatus(doc,IngestionStatus.COMPLETED,100);
        } catch(Exception e) {
            doc.setIngestionStatus(IngestionStatus.FAILED);doc.setErrorMessage(e.getMessage());
            documents.save(doc);
        }
    }
    private void setStatus(Document doc,IngestionStatus status,int progress) {
        doc.setIngestionStatus(status);doc.setProgress(progress);documents.save(doc);
    }
    public void delete(UUID id) throws Exception {
        Document doc=documents.findById(id).orElseThrow();
        qdrant.deleteDocument(id);
        documents.delete(doc);
        Files.deleteIfExists(Paths.get(doc.getFilePath()));
    }
}
