package com.example.spring.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OllamaService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String ollamaUrl = "http://localhost:11434/api/chat";

    // Статистика
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private final AtomicLong totalChars = new AtomicLong(0);

    public String sendMessage(String message) throws IOException, InterruptedException {
        LocalDateTime now = LocalDateTime.now();

        String json = """
                {
                  "model": "gemma:2b",
                  "messages": [
                    {"role": "user", "content": "%s"}
                  ],
                  "stream": false
                }
                """.formatted(message);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ollamaUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode root = mapper.readTree(response.body());
        String modelResponse = "";
        if (root.has("message") && root.get("message").has("content")) {
            modelResponse = root.get("message").get("content").asText();
        }

        // Логирование
        System.out.println("[" + now + "] User: " + message);
        System.out.println("[" + now + "] Ollama: " + modelResponse);

        // Обновление статистики
        requestCount.incrementAndGet();
        totalChars.addAndGet(modelResponse.length());

        return modelResponse;
    }

    // Геттеры статистики
    public int getRequestCount() {
        return requestCount.get();
    }

    public long getTotalChars() {
        return totalChars.get();
    }
}
