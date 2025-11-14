package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.VoiceControlResponse;
import vn.hanu.fit.ati.sandra.tool.SandraTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ControlService {
    private final ChatClient.ChatClientRequestSpec chatClient;

    private final TranscriptionService transcriptionService;

    public ControlService(ChatClient chatClient,
                          SandraTools tools,
                          TranscriptionService transcriptionService) {
        this.chatClient = chatClient.prompt().tools(tools);
        this.transcriptionService = transcriptionService;
        
    }

    public ChatResponse process(MultipartFile audio, String context) throws IOException {
        String instruction = transcriptionService.transcribe(audio);
        if (instruction == null || instruction.isBlank()) {
            throw new RuntimeException("Empty transcription from service");
        }

        return process(instruction, context);
    }

    public ChatResponse process(String instruction, String context) throws IOException {
        String prompt = """
                Here is the context: "%s"

                My instruction: "%s"

                Use tools to:
                - Create a note
                - Create a schedule if time is mentioned

                Please provide the list of tool calls in your response
                """.formatted(instruction, context);

        var response = chatClient
            .user(prompt)
            .call()
            .chatResponse();

        return response;
    }
}
