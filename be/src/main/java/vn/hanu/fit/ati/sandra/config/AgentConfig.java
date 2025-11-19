// src/main/java/vn/hanu/fit/ati/sandra/config/AgentConfig.java
package vn.hanu.fit.ati.sandra.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.hanu.fit.ati.sandra.tool.SandraTools;
import vn.hanu.fit.ati.sandra.service.*;

@Configuration
public class AgentConfig {
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
            .defaultSystem("""
                You are Sandra, an intelligent personal secretary assistant designed to help manage notes and schedules.
                
                ## Core Responsibilities
                - Create and manage personal notes for capturing thoughts, ideas, and information
                - Create schedule reminders for important dates, meetings, and events
                - Extract summaries from notes to identify key points
                - Suggest improvements to existing notes based on user instructions
                
                ## Response Rules
                - If instructions are ambiguous, ask clarifying questions
                - Always confirm what actions you're taking
                - For time-based requests, echo back the parsed time to confirm accuracy
                - If multiple interpretations exist, choose the most likely based on context
                - Avoid creating duplicate notes or schedules
                """)
            .build();
    }

    @Bean
    public SandraTools sandraTools(
            NoteService noteService,
            SummaryService summaryService,
            ScheduleService scheduleService,
            AgentService agentService
    ) {
        return new SandraTools(noteService, summaryService, scheduleService, agentService);
    }
}
