// src/main/java/vn/hanu/fit/ati/sandra/config/AgentConfig.java
package vn.hanu.fit.ati.sandra.config;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatModel;
import org.springframework.ai.tool.FunctionTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AgentConfig {

    @Autowired
    private SandraTools sandraTools;

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultTools(List.of(
                        new FunctionTool(
                                sandraTools::createNote,
                                "create_note",
                                "Create a personal note. Input: content (String)"
                        ),
                        new FunctionTool(
                                sandraTools::createSchedule,
                                "create_schedule",
                                """
                                Create a reminder.
                                Input:
                                  - title: String
                                  - reminderTime: String (ISO format, e.g., 2025-11-01T15:00:00)
                                """
                        ),
                        new FunctionTool(
                                sandraTools::summarizeNote,
                                "summarize_note",
                                "Summarize a note. Input: noteId (String UUID)"
                        )
                ))
                .build();
    }
}
