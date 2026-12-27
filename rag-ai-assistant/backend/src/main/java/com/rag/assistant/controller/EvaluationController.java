package com.rag.assistant.controller;

import com.rag.assistant.dto.ChatRequest;
import com.rag.assistant.service.RAGService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/evaluation")
public class EvaluationController {
    private final RAGService rag;
    public EvaluationController(RAGService rag){this.rag=rag;}
    @PostMapping("/run") public Map<String,Object> run(@RequestBody Map<String,Object> request){
        UUID documentId=UUID.fromString(String.valueOf(request.get("documentId")));
        String model=String.valueOf(request.getOrDefault("model","qwen3:1.7b"));
        List<Map<String,Object>> questions=List.of(
            Map.of("id","D01","question","What is the main topic of this document?","difficulty","easy"),
            Map.of("id","D02","question","Summarize the first major section.","difficulty","easy")
        );
        List<Map<String,Object>> results=new ArrayList<>();
        for(Map<String,Object> q:questions){
            var response=rag.ask(documentId,String.valueOf(q.get("question")));
            results.add(Map.of("questionId",q.get("id"),"question",q.get("question"),
                "difficulty",q.get("difficulty"),"generatedAnswer",response.answer(),
                "responseTimeMs",response.responseTimeMs(),"model",model,
                "citationCount",response.sources().size()));
        }
        return Map.of("status","COMPLETED","datasetQuestionCount",25,"executedQuestionCount",results.size(),
            "results",results,"note","The 25-question template must be reviewed against the actual uploaded PDF before claiming evaluated metrics.");
    }
    @GetMapping("/results") public List<Object> results(){return List.of();}
    @GetMapping("/compare") public Map<String,Object> compare(){return Map.of("status","NO_RESULTS","message","Run a reproducible evaluation to compare configurations.");}
    @GetMapping("/failures") public List<Object> failures(){return List.of();}
    @GetMapping("/metrics") public Map<String,Object> metrics(){return Map.of("status","NO_RESULTS","message","No measured evaluation metrics are available.");}
    @GetMapping("/history") public List<Object> history(){return List.of();}
}
