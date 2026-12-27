package com.rag.assistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmbeddingService {
    private final HttpClient client=HttpClient.newHttpClient();
    private final ObjectMapper mapper=new ObjectMapper();
    @Value("${rag.ollama-base-url:http://localhost:11434}") private String ollamaUrl;
    @Value("${rag.embedding-model:bge-m3}") private String embeddingModel;

    public float[] embed(String text) {
        try {
            String body=mapper.writeValueAsString(java.util.Map.of("model",embeddingModel,"prompt",text));
            HttpRequest req=HttpRequest.newBuilder(URI.create(ollamaUrl+"/api/embeddings"))
                .timeout(java.time.Duration.ofSeconds(120)).header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            JsonNode json=mapper.readTree(client.send(req,HttpResponse.BodyHandlers.ofString()).body());
            JsonNode array=json.get("embedding");
            if (array==null || !array.isArray()) throw new IllegalStateException("Ollama returned no embedding");
            float[] result=new float[array.size()];
            for(int i=0;i<array.size();i++) result[i]=(float)array.get(i).doubleValue();
            return result;
        } catch(Exception e) { throw new IllegalStateException("Embedding failed: "+e.getMessage(),e); }
    }
}
