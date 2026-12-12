package com.genai.AITesting.TestingSupportService;

import com.genai.AITesting.TestingSupportService.models.AgentResponse;
import com.genai.AITesting.TestingSupportService.tools.DeliveryEstimateTool;
import com.genai.AITesting.TestingSupportService.tools.OrderStatusTool;
import com.genai.AITesting.TestingSupportService.tools.RefundAmoutTool;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import org.springframework.ai.document.Document;

import javax.print.Doc;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class SupportService {

    private ChatClient chatClient;
    private final VectorStore vectorStore;
    private final OrderStatusTool orderStatusTool;
    private final DeliveryEstimateTool deliveryEstimateTool;
    private final RefundAmoutTool refundAmoutTool;
    private final ToolTracker toolTracker;

    @Value("classpath*:knowledge/*.txt")
    private Resource[] policyFiles;

    public SupportService(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            OrderStatusTool orderStatusTool,
            DeliveryEstimateTool deliveryEstimateTool,
            RefundAmoutTool refundAmoutTool,
            ToolTracker toolTracker) {

        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
        this.orderStatusTool = orderStatusTool;
        this.deliveryEstimateTool = deliveryEstimateTool;
        this.refundAmoutTool = refundAmoutTool;
        this.toolTracker = toolTracker;
    }


    @PostConstruct
    public void loadKnowledgeBase() throws IOException {
        List<Document> documents = new ArrayList<>();

        for(Resource resource: policyFiles) {

            String content = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            String fileName = resource.getFilename();

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("source", fileName);

            Document document = new Document(content, metadata);
            documents.add(document);
        }

        vectorStore.add(documents);
        System.out.println("Knowledge base loaded: " + documents.size() + " documents");
    }


    public AgentResponse chat(String question) {

        // Every request starts with a fresh trace.
        // Later our evals will inspect this.
        toolTracker.clear();

        // Retrieve the most relevant company policies
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                .query(question)
                .topK(1)
                .build()
        );


        // Convert retrieved documents into context for the LLM
        StringBuilder contextBuilder = new StringBuilder();
        List<String> retrievedDocuments = new ArrayList<>();

        for(Document document : documents){
            String source = String.valueOf(document.getMetadata().get("source"));
            retrievedDocuments.add(source);
            contextBuilder.append("SOURCE : ").append(source).append("\n");
            contextBuilder.append(document.getText()).append("\n\n");
        }
        String context = contextBuilder.toString();

        // Give the LLM: policy context, user question, available tools
        String SYSTEM_PROMPT =
                "You are an e-commerce customer support agent.\n\n" +

                        "Use the supplied POLICY CONTEXT for questions about company policies.\n\n" +

                        "Use tools only when the user asks for information about a " +
                        "specific order and provides an order ID such as ORD-101.\n\n" +

                        "Do not call an order tool for general policy questions.\n\n" +

                        "If the user already provides enough information in the question, " +
                        "use that information directly instead of calling a tool.\n\n" +

                        "For example, if the user says an item was received three weeks ago, " +
                        "treat that as known information and compare it with the return policy. " +
                        "Do not call getOrderStatus unless an order ID is provided and " +
                        "order-specific information is actually required.\n\n" +

                        "Tool selection rules:\n" +

                        "1. Current status of a specific order -> getOrderStatus\n" +
                        "2. Expected delivery date of a specific order -> getDeliveryEstimate\n" +
                        "3. Refund amount for a specific order -> getRefundAmount\n\n" +

                        "If return eligibility is asked for a specific order ID, " +
                        "and delivery information is not already provided by the user, " +
                        "use getOrderStatus and combine the result with the return policy.\n\n" +

                        "Never guess order-specific information.\n\n" +

                        "The retrieved policy context may sometimes be unrelated. " +
                        "Ignore irrelevant policy information.\n\n" +

                        "POLICY CONTEXT:\n" +
                        context;


        // Ask the model. Spring AI handles the tool-call loop automatically
        String answer = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .tools(orderStatusTool, deliveryEstimateTool, refundAmoutTool)
                .call()
                .content();

        // Return both: answer for user and trace for evaluation
        return new AgentResponse(
                answer,
                retrievedDocuments,
                toolTracker.getToolsUsed(),
                toolTracker.getToolArguments(),
                toolTracker.getToolResults(),
                context
        );
    }
}
