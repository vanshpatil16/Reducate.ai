package com.rag.assistant.service;

import com.rag.assistant.dto.ChatResponse;
import com.rag.assistant.entity.*;
import com.rag.assistant.repository.*;
import com.rag.assistant.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ChatService {
    private final RAGService rag;
    private final ChatSessionRepository sessions;
    private final ChatMessageRepository messages;
    private final DocumentRepository documents;
    @Value("${rag.generation-model:qwen3:1.7b}") private String model;
    public ChatService(RAGService rag,ChatSessionRepository s,ChatMessageRepository m,DocumentRepository d){
        this.rag=rag;this.sessions=s;this.messages=m;this.documents=d;
    }
    @Transactional
    public ChatResponse ask(UUID documentId,UUID sessionId,String question){
        ChatSession session;
        if(sessionId!=null) {
            session=sessions.findById(sessionId).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND,"Chat session not found"));
            if(!session.getDocument().getId().equals(documentId))
                throw new ApiException(HttpStatus.BAD_REQUEST,"Chat session belongs to a different document");
        } else {
            Document d=documents.findById(documentId).orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND,"Document not found"));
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
