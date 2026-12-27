package com.rag.assistant.repository;
import com.rag.assistant.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, UUID> {}
