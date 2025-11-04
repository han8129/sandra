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
    public VoiceControlResponse process(MultipartFile audio, String context) throws IOException {
            String instruction = transcriptionService.transcribe(audio);
            if (instruction == null || instruction.isBlank()) {
                throw new RuntimeException("Empty transcription from service");
            }

            return process(instruction, context);
    }

    public VoiceControlResponse process(String instruction, String context) throws IOException {
            // 2. LLM with tools
            ChatResponse llmResponse = callLlmWithTools(instruction, context);
            log.info("LLM response: \n{}", llmResponse);

            // 3. Extract tool results
            UUID noteId = extractUuid(llmResponse, "create_note");
            UUID scheduleId = extractUuid(llmResponse, "create_schedule");
            String summary = extractString(llmResponse, "create_summary");

            return new VoiceControlResponse(
                    noteId,
                    instruction,
                    summary,
                    scheduleId,
                    null,
                    "Voice processed via Python + AI agent"
            );
    }

    private ChatResponse callLlmWithTools(String instruction, String context) {
        String prompt = """
                You are Sandra, my personal secretary.
                Here is the context: "%s"

                My instruction: "%s"

                Use tools to:
                - Create a note
                - Create a schedule if time is mentioned
                - Summarize if needed

                Respond with tool calls only.
                """.formatted(instruction, context);

        return chatClient.prompt()
            .user(prompt)
            .tools(this.tools)
            .call()
            .chatResponse();
    }

    private UUID extractUuid(ChatResponse response, String toolName) {
        return response.getResults().stream()
                .filter(r -> r.getMetadata().containsKey("functionName")
                        && toolName.equals(r.getMetadata().get("functionName")))
                .findFirst()
                .map(r -> {
                    try {
                        String json = r.getOutput().getText();
                        String uuid = json.replaceAll(".*\"([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})\".*", "$1");
                        return UUID.fromString(uuid);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .orElse(null);
    }

    private String extractString(ChatResponse response, String toolName) {
        return response.getResults().stream()
                .filter(r -> r.getMetadata().containsKey("functionName")
                        && toolName.equals(r.getMetadata().get("functionName")))
                .findFirst()
                .map(r -> r.getOutput().getText())
                .orElse(null);
    }

    @Autowired private ChatClient chatClient;
    @Autowired private SandraTools tools;
    @Autowired private TranscriptionService transcriptionService;
}
