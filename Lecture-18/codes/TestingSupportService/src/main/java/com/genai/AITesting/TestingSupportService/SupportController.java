package com.genai.AITesting.TestingSupportService;

import com.genai.AITesting.TestingSupportService.models.AgentResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/chat")
    public AgentResponse chat(@RequestParam String message) {
        return supportService.chat(message);
    }
}
