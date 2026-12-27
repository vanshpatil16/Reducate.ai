package com.rag.assistant.service;

import com.fasterxml.jackson.databind.*;
import com.rag.assistant.dto.*;
import com.rag.assistant.repository.QdrantRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.util.*;

@Service
public class RAGService {
    private final EmbeddingService embeddingService;
    private final QdrantRepository qdrant;
    private final PromptService promptService;
    private final HttpClient client=HttpClient.newHttpClient();
    private final ObjectMapper mapper=new ObjectMapper();
    @Value("${rag.ollama-base-url:http://localhost:11434}") private String ollamaUrl;
    @Value("${rag.generation-model:qwen3:1.7b}") private String model;
    @Value("${rag.top-k:5}") private int topK;
    @Value("${rag.similarity-threshold:0.45}") private double threshold;
    @Value("${rag.temperature:0.1}") private double temperature;
    @Value("${rag.max-output-tokens:1200}") private int maxTokens;

    public RAGService(EmbeddingService e,QdrantRepository q,PromptService p){this.embeddingService=e;this.qdrant=q;this.promptService=p;}

    public ChatResponse ask(UUID documentId,String question) {
        long start=System.nanoTime();
        float[] query=embeddingService.embed(question);
        List<Map<String,Object>> retrieved;
        try { retrieved=qdrant.search(query,documentId,topK,threshold); }
        catch(Exception e){throw new IllegalStateException("Vector retrieval failed: "+e.getMessage(),e);}
        List<SourceCitation> sources=new ArrayList<>();
        for(Map<String,Object> r:retrieved){
            @SuppressWarnings("unchecked") Map<String,Object> payload=(Map<String,Object>)r.get("payload");
            sources.add(new SourceCitation(String.valueOf(payload.get("filename")),
                ((Number)payload.getOrDefault("startPage",1)).intValue(),
                ((Number)payload.getOrDefault("startPage",1)).intValue(),
                ((Number)payload.getOrDefault("endPage",1)).intValue(),
                String.valueOf(payload.get("chunkId")),String.valueOf(payload.get("text")),
                ((Number)r.get("score")).doubleValue()));
        }
        String answer;
        if(sources.isEmpty()) answer="I could not find sufficient information to answer this question from the uploaded document.";
        else answer=generate(promptService.build(question,sources));
        long ms=(System.nanoTime()-start)/1_000_000;
        return new ChatResponse(answer,sources,sources.isEmpty()?"ABSTAINED":"SUCCESS",model,ms);
    }
    private String generate(String prompt) {
        try{
            Map<String,Object> body=Map.of("model",model,"messages",List.of(
                Map.of("role","system","content","Return concise, factual answers grounded only in supplied context."),
                Map.of("role","user","content",prompt)),
                "stream",false,"options",Map.of("temperature",temperature,"num_predict",maxTokens));
            HttpRequest req=HttpRequest.newBuilder(URI.create(ollamaUrl+"/api/chat"))
                .timeout(java.time.Duration.ofSeconds(180)).header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body))).build();
            HttpResponse<String> response=client.send(req,HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()!=200) throw new IllegalStateException("Ollama unavailable: "+response.body());
            JsonNode json=mapper.readTree(response.body());
            return json.path("message").path("content").asText("");
        }catch(Exception e){throw new IllegalStateException("Generation failed: "+e.getMessage(),e);}
    }
}
