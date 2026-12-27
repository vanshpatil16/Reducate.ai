package com.rag.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class RagAssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagAssistantApplication.class, args);
    }
}
