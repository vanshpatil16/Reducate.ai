package com.rag.assistant.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/configuration")
public class ConfigurationController {
    @Value("${rag.generation-model:qwen3:1.7b}") String generation;
    @Value("${rag.embedding-model:bge-m3}") String embedding;
    @Value("${rag.chunk-size:500}") int chunkSize;
    @Value("${rag.chunk-overlap:75}") int overlap;
    @Value("${rag.top-k:5}") int topK;
    @Value("${rag.similarity-threshold:0.45}") double threshold;
    @GetMapping public Map<String,Object> get(){return Map.of("generationModel",generation,"embeddingModel",embedding,
        "chunkSize",chunkSize,"overlap",overlap,"topK",topK,"similarityThreshold",threshold);}
}
