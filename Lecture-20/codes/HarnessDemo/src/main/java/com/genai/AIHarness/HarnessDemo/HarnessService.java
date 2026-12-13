package com.genai.AIHarness.HarnessDemo;

import com.genai.AIHarness.HarnessDemo.models.TaskState;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class HarnessService {

    private final ChatClient chatClient;

    // fake database
    private final Map<String, TaskState> tasks = new HashMap<>();

    public HarnessService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public TaskState getTask(String id) {return tasks.get(id);
    }
    
    public TaskState run(String version, String mode) {
        TaskState task = new TaskState(UUID.randomUUID().toString(), version, mode);

        tasks.put(task.id, task);

        task.history.add("USER : Prepare release notes for version " + version);

        try{
            task.steps.add("Asking AI to fetch Jira tickets");

            String reply = chatClient.prompt()
                    .system("You are a release assistant. Call getTickets before answering")
                    .user("Call getTickets for version " + version + " . Do not invent tickets.")
                    .tools(new JiraTools(task))
                    .call()
                    .content();

            if(task.tickets.isEmpty()) {
                task.status = "FAILED";
                task.error = "Jira tool did not return tickets";
                return task;
            }

            task.history.add("ASSISTANT : " + reply);


            //2 . Our Harness controls generation, validation and retries
            for(int i=1;i<=3;i++) {
                task.attempt = i;
                task.steps.add("Generating draft " + i);

                String context = buildContext(task);

                task.draft = chatClient.prompt()
                        .system("You are a professional software reelase notes writer. " +
                                "Create clear, customer-friendly release notes. " +
                                "Use only the provided Jira tickets. " +
                                "Organize changes under Feature, Improvements, and Bug Fixes" +
                                "Include every ticket ID exactly as provided. " +
                                "Do not invent changes. " +
                                "Return only the release notes"
                        )
                        .user(context)
                        .call()
                        .content();

                // Deliberately introduce one mistake for the demo
                if("missing".equals(mode) && i == 1) {
                    task.draft = task.draft.replace("FD-105", "");
                }

                task.history.add("ASSISTANT DRAFT " + i + ": " + task.draft);

                // Our entire evaluation: does the draft contain all four IDs ?
                task.error = "";

                for(String id : Arrays.asList("FD-101", "FD-102", "FD-104", "FD-105")){
                    if(!task.draft.contains(id)) {
                        task.error += id + " is missing";
                    }
                }

                if(task.error.isEmpty()) {
                    task.status = "COMPLETED";
                    task.steps.add("Validation passed. Task completed");
                    return task;
                }

                task.steps.add("Validation failed : " + task.error);
                task.history.add("VALIDATOR : " + task.error);
            }

            task.status = "FAILED";
            task.error = "Still invalid after three drafts. " + task.error;


        }catch (Exception e) {
            task.status = "FAILED";
            task.error = e.getMessage() == null ? "Task failed" : e.getMessage();
        }
        return task;
    }

    private String buildContext(TaskState task) {
        String context = "ORIGINAL USER REQUEST: \n" +
                task.history.getFirst() +

                "\n\n RELEASE VERSION: \n" +
                task.version +

                "\n\n CURRNT PROGRESS: \n" +
                "Draft attempt " + task.attempt + " of 3" +

                "\n\n COMPLETED JIRA TICKETS (SOURCE OF TRUTH) : \n" +
                task.tickets;

        if(task.attempt == 1) {
            context +=
                    """
                        YOUR CURRENT TASK : 
                        Prepare the first release notes draft
                        using all the complete Jira tickets;
                    """;
        } else {
            context +=
                    "\n\n PREVIOUS DRAFT: \n" + task.draft +
                    "\n\n VALIDATION ERRORS:\n" + task.error +
                    "\n\n YOUR CURRENT TASK: \n" +
                    "Correct the previous draft. " +
                    "Fix every validation error while preserving the correct information";
        }
        return context;
    }

}
