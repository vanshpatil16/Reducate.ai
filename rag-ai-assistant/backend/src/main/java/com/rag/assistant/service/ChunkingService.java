package com.rag.assistant.service;

import com.rag.assistant.ingestion.DocumentChunkRecord;
import com.rag.assistant.ingestion.PageText;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ChunkingService {
    @Value("${rag.chunk-size:500}") private int chunkSize;
    @Value("${rag.chunk-overlap:75}") private int overlap;

    public List<DocumentChunkRecord> chunk(List<PageText> pages) {
        List<DocumentChunkRecord> result = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();
        int startPage=pages.isEmpty()?0:pages.get(0).pageNumber();
        int endPage=startPage;
        int index=0;
        for (PageText page: pages) {
            if (!page.text().isBlank()) {
                if (buffer.length()>0) buffer.append("\n\n");
                buffer.append(page.text());
                endPage=page.pageNumber();
            }
            if (countWords(buffer.toString()) >= chunkSize) {
                String text=buffer.toString();
                result.add(new DocumentChunkRecord(UUID.randomUUID(),index++,startPage,endPage,
                    inferSection(text),text.trim()));
                String retained=lastWords(text,overlap);
                buffer.setLength(0); buffer.append(retained);
                startPage=endPage;
            }
        }
        if (!buffer.toString().isBlank()) result.add(new DocumentChunkRecord(UUID.randomUUID(),index,
            startPage,endPage,inferSection(buffer.toString()),buffer.toString().trim()));
        return result;
    }
    private String inferSection(String text) {
        return text.lines().filter(l -> !l.isBlank()).findFirst().orElse("Document").strip();
    }
    private int countWords(String text) {
        return text.isBlank()?0:text.trim().split("\\s+").length;
    }
    private String lastWords(String text,int count) {
        String[] words=text.trim().split("\\s+");
        if(words.length<=count)return text.trim();
        return String.join(" ",Arrays.copyOfRange(words,Math.max(0,words.length-count),words.length));
    }
}
