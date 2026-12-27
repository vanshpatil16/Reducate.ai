package com.rag.assistant.repository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.net.URI;
import java.net.http.*;
import java.util.*;

@Repository
public class QdrantRepository {
    private final HttpClient client=HttpClient.newHttpClient();
    private final ObjectMapper mapper=new ObjectMapper();
    @Value("${rag.qdrant-url:http://localhost:6333}") private String qdrantUrl;
    public static final String COLLECTION="university_document_chunks";

    public void ensureCollection(int dimension) throws Exception {
        String body=mapper.writeValueAsString(Map.of("vectors",Map.of("size",dimension,"distance","Cosine")));
        send("PUT","/collections/"+COLLECTION,body);
    }
    public void upsert(List<Map<String,Object>> points) throws Exception {
        send("PUT","/collections/"+COLLECTION+"/points",
            mapper.writeValueAsString(Map.of("points",points)));
    }
    public List<Map<String,Object>> search(float[] vector, UUID documentId, int topK, double threshold) throws Exception {
        Map<String,Object> must=Map.of("key","documentId","match",Map.of("value",documentId.toString()));
        Map<String,Object> body=Map.of("vector",floats(vector),"limit",topK,"score_threshold",threshold,
            "with_payload",true,"filter",Map.of("must",List.of(must)));
        JsonNode response=sendJson("POST","/collections/"+COLLECTION+"/points/search",
            mapper.writeValueAsString(body));
        List<Map<String,Object>> results=new ArrayList<>();
        JsonNode result=response.get("result");
        if(result!=null) for(JsonNode p:result) {
            Map<String,Object> r=new HashMap<>();
            r.put("score",p.path("score").doubleValue());
            r.put("payload",mapper.convertValue(p.path("payload"),Map.class));
            results.add(r);
        }
        return results;
    }
    public void deleteDocument(UUID documentId) throws Exception {
        Map<String,Object> filter=Map.of("must",List.of(Map.of("key","documentId",
            "match",Map.of("value",documentId.toString()))));
        send("POST","/collections/"+COLLECTION+"/points/delete",
            mapper.writeValueAsString(Map.of("filter",filter)));
    }
    private JsonNode sendJson(String method,String path,String body) throws Exception {
        HttpRequest req=HttpRequest.newBuilder(URI.create(qdrantUrl+path))
            .timeout(java.time.Duration.ofSeconds(30)).header("Content-Type","application/json")
            .method(method,HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response=client.send(req,HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()>=300) throw new IllegalStateException("Qdrant error "+response.statusCode()+": "+response.body());
        return mapper.readTree(response.body());
    }
    private void send(String method,String path,String body) throws Exception { sendJson(method,path,body); }
    private float[] floats(float[] v){return v;}
}
