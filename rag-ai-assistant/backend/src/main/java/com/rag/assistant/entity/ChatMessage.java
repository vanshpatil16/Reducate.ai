package com.rag.assistant.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="chat_messages")
public class ChatMessage {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(optional=false) @JoinColumn(name="session_id") private ChatSession session;
    @Column(columnDefinition="text", nullable=false) private String question;
    @Column(columnDefinition="text") private String answer;
    @Column(name="model_name") private String modelName;
    @Column(name="response_time_ms") private long responseTimeMs;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public ChatSession getSession(){return session;} public void setSession(ChatSession session){this.session=session;}
    public String getQuestion(){return question;} public void setQuestion(String question){this.question=question;}
    public String getAnswer(){return answer;} public void setAnswer(String answer){this.answer=answer;}
    public String getModelName(){return modelName;} public void setModelName(String modelName){this.modelName=modelName;}
    public long getResponseTimeMs(){return responseTimeMs;} public void setResponseTimeMs(long responseTimeMs){this.responseTimeMs=responseTimeMs;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
