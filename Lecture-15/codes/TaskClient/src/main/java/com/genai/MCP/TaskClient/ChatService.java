package com.genai.MCP.TaskClient;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final McpSyncClient mcpSyncClient;

    public ChatService(ChatClient.Builder builder, ToolCallbackProvider mcpTools, List<McpSyncClient> mcpSyncClients) {
        this.chatClient = builder.defaultTools(mcpTools).build();
        this.mcpSyncClient = mcpSyncClients.get(0);
    }

    public String chat(String message) {

        String guidelines = readTaskGuidelines();

        String SYSTEM_PROMPT = """
                    You are a task management assistant.
                    
                    Use the following task management guidelines whenever
                    they are relevant to the user's question.
                    
                    TASK_GUIDELINES : 
                    
                    %s
                """.formatted(guidelines);

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .call()
                .content();
    }

    private String readTaskGuidelines() {
        McpSchema.ReadResourceResult result = mcpSyncClient.readResource(
                McpSchema.ReadResourceRequest
                        .builder("task://guidelines")
                        .build()
        );

        McpSchema.TextResourceContents contents = (McpSchema.TextResourceContents) result.contents().getFirst();

        return contents.text();
    }

    public String planDay(String hours) {

        McpSchema.GetPromptResult result = mcpSyncClient.getPrompt(
                McpSchema.GetPromptRequest
                        .builder("plan_day")
                        .arguments(Map.of("availableHours", hours))
                        .build()
        );

        McpSchema.TextContent content =
                (McpSchema.TextContent) result.messages().getFirst().content();

        String generatedPrompt = content.text();

        return chatClient.prompt()
                .user(generatedPrompt)
                .call()
                .content();
    }

}
