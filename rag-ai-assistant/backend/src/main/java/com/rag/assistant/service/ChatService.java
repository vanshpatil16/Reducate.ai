package com.rag.assistant.service;

import com.rag.assistant.dto.ChatResponse;
import com.rag.assistant.entity.*;
import com.rag.assistant.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ChatService {
    private final RAGService rag;
    private final ChatSessionRepository sessions;
    private final ChatMessageRepository messages;
    @Value("${rag.generation-model:qwen3:1.7b}") private String model;
    public ChatService(RAGService rag,ChatSessionRepository s,ChatMessageRepository m){this.rag=rag;this.sessions=s;this.messages=m;}
    @Transactional
    public ChatResponse ask(UUID documentId,UUID sessionId,String question){
        ChatSession session;
        if(sessionId!=null) session=sessions.findById(sessionId).orElseThrow();
        else {
            Document d=new Document();d.setId(documentId);
            session=new ChatSession();
            session.setDocument(d);session=sessions.save(session);
        }
        ChatResponse response=rag.ask(documentId,question);
        ChatMessage message=new ChatMessage();
        message.setSession(session);message.setQuestion(question);message.setAnswer(response.answer());
        message.setModelName(model);message.setResponseTimeMs(response.responseTimeMs());
        messages.save(message);
        return response;
    }
}
