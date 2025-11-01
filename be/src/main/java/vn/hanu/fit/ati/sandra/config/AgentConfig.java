// src/main/java/vn/hanu/fit/ati/sandra/config/AgentConfig.java
package vn.hanu.fit.ati.sandra.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import vn.hanu.fit.ati.sandra.tool.SandraTools;

@Configuration
public class AgentConfig {

    @Autowired
    private SandraTools sandraTools;

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }
}
