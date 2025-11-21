package com.example.spring.controller;

import com.example.spring.service.OllamaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    private final OllamaService ollamaService;

    public StatsController(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    @GetMapping("/chat/stats")
    public String getStats() {
        return "Requests made: " + ollamaService.getRequestCount() +
                ", Total characters received: " + ollamaService.getTotalChars();
    }
}
