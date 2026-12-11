package com.genai.MCP.TaskClient;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(path = "/ask")
    public String ask(@RequestBody String message) {
        return chatService.chat(message);
    }

    @PostMapping("/plan")
    public String plan(@RequestBody String hours) {
        return chatService.planDay(hours);
    }
}
