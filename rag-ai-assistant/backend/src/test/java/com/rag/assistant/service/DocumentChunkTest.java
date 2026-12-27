package com.rag.assistant.service;

import com.rag.assistant.entity.DocumentChunk;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DocumentChunkTest {
    @Test
    void pageRangeMetadataIsRetained() {
        DocumentChunk chunk=new DocumentChunk();
        chunk.setStartPage(18);chunk.setEndPage(19);chunk.setPageNumber(18);chunk.setContent("evidence");
        assertEquals(18,chunk.getStartPage());
        assertEquals(19,chunk.getEndPage());
        assertEquals("evidence",chunk.getContent());
    }
}
