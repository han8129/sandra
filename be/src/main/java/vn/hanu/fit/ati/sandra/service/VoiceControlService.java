package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.*;
import vn.hanu.fit.ati.sandra.tool.SandraTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class VoiceControlService {

    @Autowired private RestTemplate restTemplate;
    @Autowired private ChatClient chatClient;

    @Value("${service.transcription.url}")
    private String pythonTranscriptionUrl;   // e.g. http://localhost:5000/transcribe

    public VoiceControlResponse processVoice(MultipartFile audio, String context) throws IOException {
        Path tempFilePath = Files.createTempFile("voice-", audio.getOriginalFilename());
        audio.transferTo(tempFilePath.toFile());

        try {
            // 1. Python transcription
            String transcription = callPythonTranscriptionService(tempFilePath.toFile());
            if (transcription == null || transcription.isBlank()) {
                throw new RuntimeException("Empty transcription from Python service");
            }

            // 2. LLM with tools
            ChatResponse llmResponse = callLlmWithTools(transcription, context);

            // 3. Extract tool results
            UUID noteId = extractUuid(llmResponse, "create_note");
            UUID scheduleId = extractUuid(llmResponse, "create_schedule");
            String summary = extractString(llmResponse, "create_summary");

            return new VoiceControlResponse(
                    noteId,
                    transcription,
                    summary,
                    scheduleId,
                    null,
                    "Voice processed via Python + AI agent"
            );

        } finally {
            Files.deleteIfExists(tempFilePath);
        }
    }

    private String callPythonTranscriptionService(File audioFile) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("audio", new FileSystemResource(audioFile));

        HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<TranscriptionResponse> response = restTemplate.postForEntity(
                pythonTranscriptionUrl, request, TranscriptionResponse.class);

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            throw new RuntimeException("Python service error: " + response.getStatusCode());
        }

        TranscriptionResponse dto = response.getBody();
        if (dto.getError() != null) {
            throw new RuntimeException("Python transcription error: " + dto.getError());
        }

        return dto.getTranscription();
    }

    private ChatResponse callLlmWithTools(String transcription, String context) {
        String prompt = """
                You are Sandra, my personal secretary.
                Here is the context: "%s"

                My instruction: "%s"

                Use tools to:
                - Create a note
                - Create a schedule if time is mentioned
                - Summarize if needed

                Respond with tool calls only.
                """.formatted(transcription, context);

        return chatClient.prompt()
            .user(prompt)
            .tools(new SandraTools())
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
}
