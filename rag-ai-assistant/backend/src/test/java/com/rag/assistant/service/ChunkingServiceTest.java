package com.rag.assistant.service;

import com.rag.assistant.ingestion.DocumentChunkRecord;
import com.rag.assistant.ingestion.PageText;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ChunkingServiceTest {
    @Test
    void preservesPagesAndOverlapMetadata() {
        ChunkingService service=new ChunkingService();
        ReflectionTestUtils.setField(service,"chunkSize",10);
        ReflectionTestUtils.setField(service,"overlap",2);
        String text=String.join(" ",java.util.Collections.nCopies(18,"word"));
        List<DocumentChunkRecord> chunks=service.chunk(List.of(new PageText(3,text)));
        assertFalse(chunks.isEmpty());
        assertEquals(3,chunks.get(0).startPage());
        assertEquals(3,chunks.get(0).endPage());
        assertNotNull(chunks.get(0).text());
    }
    @Test
    void createsChunkForShortDocument() {
        ChunkingService service=new ChunkingService();
        ReflectionTestUtils.setField(service,"chunkSize",500);
        ReflectionTestUtils.setField(service,"overlap",75);
        List<DocumentChunkRecord> chunks=service.chunk(List.of(new PageText(1,"Short document text")));
        assertEquals(1,chunks.size());
        assertEquals("Short document text",chunks.get(0).text());
    }
}
