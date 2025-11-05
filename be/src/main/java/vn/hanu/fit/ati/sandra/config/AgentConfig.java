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
            .defaultSystem("You are Sandre - my personal secretary")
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
