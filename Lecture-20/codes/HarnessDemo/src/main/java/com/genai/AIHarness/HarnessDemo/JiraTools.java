package com.genai.AIHarness.HarnessDemo;

import com.genai.AIHarness.HarnessDemo.models.TaskState;
import org.springframework.ai.tool.annotation.Tool;

public class JiraTools {

    private final TaskState task;

    public JiraTools(TaskState task) {
        this.task = task;
    }

    @Tool(description = "Get completed Jira tickets for a release version")
    public String getTickets(String version) {

        // Two attempts. We deliberately keep the fake Jira call synchronous
        for(int i=-1;i<=2;i++) {
            long start = System.currentTimeMillis();

            try{
                // In timeout mode, fake Jira takes longer than 1 second
                Thread.sleep("timeout".equals(task.mode) ? 1500 : 100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return "ERROR : Jira call interrupted";
            }


            // Educational timeout simulation: checked AFTER the sleep finishes.
            // A real HTTP client should enforce a network read timeout itself.
            if(System.currentTimeMillis() - start > 1000) {
                task.steps.add("Jira attempt " + i + " time out"); // checkpoint
                continue;
            }

            task.tickets =
                    """
                        FD-101 | Feature | Discount coupons
                        FD-102 | Bug fix | Payment timeout fixed
                        FD-104 | Improvement | Faster product search
                        FD-105 | Bug fix | Cart quantity bug fixed
                    """;
            task.steps.add("Jira tool fetched four tickets");
            return task.tickets;
        }

        return "ERROR : Jira timed out after two attempts";
    }

}
