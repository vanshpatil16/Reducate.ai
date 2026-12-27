package com.rag.assistant.controller;
import com.rag.assistant.dto.*;
import com.rag.assistant.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chat;
    public ChatController(ChatService chat){this.chat=chat;}
    @PostMapping("/ask") public ChatResponse ask(@Valid @RequestBody ChatRequest request){
        return chat.ask(request.documentId(),request.sessionId(),request.question());
    }
}
