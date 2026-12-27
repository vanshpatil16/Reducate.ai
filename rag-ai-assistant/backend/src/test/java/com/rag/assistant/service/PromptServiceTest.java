package com.rag.assistant.service;

import com.rag.assistant.dto.SourceCitation;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PromptServiceTest {
    @Test
    void promptContainsGroundingAndPageMetadata() {
        PromptService service=new PromptService();
        String prompt=service.build("What is AI?",List.of(
            new SourceCitation("sample.pdf",4,4,5,"chunk-1","AI is...",0.91)));
        assertTrue(prompt.contains("Answer strictly using the retrieved context"));
        assertTrue(prompt.contains("Page 4"));
        assertTrue(prompt.contains("chunk-1"));
        assertTrue(prompt.contains("What is AI?"));
    }
}
