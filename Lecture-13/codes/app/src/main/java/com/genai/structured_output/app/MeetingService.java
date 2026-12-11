package com.genai.structured_output.app;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class MeetingService {

    private final ChatClient chatClient;

    public MeetingService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public MeetingDetails schedule(String message) {
        String SYSTEM_PROMPT = """
                    You extract meeting information from the user's request.
                
                    Today's date is %s.

                    Rules:

                    - Convert relative dates like today and tomorrow
                      into yyyy-MM-dd format.

                    - Convert time into 24-hour HH:mm format.

                    - If title is missing, create a simple title.

                    - If duration is missing, use 30 minutes.

                    - Do not invent attendee, date or time.

                    - If information is missing, keep it blank.
                """.formatted(LocalDate.now());

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .call()
                .entity(MeetingDetails.class);
    }
}
