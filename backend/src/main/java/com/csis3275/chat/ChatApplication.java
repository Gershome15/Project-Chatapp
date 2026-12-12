package com.csis3275.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CSIS 3275 - Chat Application
 * BACKEND Gershome
 *
 */
@SpringBootApplication
public class ChatApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatApplication.class, args);
        System.out.println("Chat backend on http://localhost:8080  (Ctrl+C to stop)");
    }
}
