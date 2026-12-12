package com.genai.AITesting.TestingSupportService.tools;

import com.genai.AITesting.TestingSupportService.ToolTracker;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class RefundAmoutTool {

    private final ToolTracker toolTracker;

    public RefundAmoutTool(ToolTracker toolTracker) {
        this.toolTracker = toolTracker;
    }


    @Tool(description = """
                Get the approved refund amount for an order.
                Use this when the user ask how much money will be refunded.
            """)
    public String getRefundAmount(@ToolParam(description = "Order ID such as ORD-101") String orderId) {

        String normalizedOrderId = orderId.trim().toUpperCase();
        String result;

        if ("ORD-103".equalsIgnoreCase(normalizedOrderId)) {
            result = "The approved refund amount for ORD-103 is INR 4999.";
        }

        else if ("ORD-101".equalsIgnoreCase(normalizedOrderId)) {
            result = "No refund has been approved for ORD-101.";
        }

        else if ("ORD-102".equalsIgnoreCase(normalizedOrderId)) {
            result = "No refund has been approved for ORD-102.";
        }
        else {
            result = "Refund information not found.";
        }

        toolTracker.record("getRefundAmount", normalizedOrderId, result);
        return result;
    }
}
