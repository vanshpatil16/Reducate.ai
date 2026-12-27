package com.rag.assistant.controller;
import com.rag.assistant.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/analytics")
public class AnalyticsController {
    private final DocumentRepository documents;
    private final ChatMessageRepository messages;
    public AnalyticsController(DocumentRepository d,ChatMessageRepository m){this.documents=d;this.messages=m;}
    @GetMapping("/dashboard") public Map<String,Object> dashboard(){
        return Map.of("totalDocuments",documents.count(),"totalQuestions",messages.count(),
            "measuredMetricsAvailable",false);
    }
}
