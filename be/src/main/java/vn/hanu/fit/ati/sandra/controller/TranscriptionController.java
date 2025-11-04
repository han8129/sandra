// src/main/java/vn/hanu/fit/ati/sandra/controller/TranscriptionController.java
package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.TranscriptionResponse;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.service.NoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/transcribe")
@Slf4j
public class TranscriptionController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NoteService noteService;

    @Value("${service.transcription.url}")
    private String transcriptionUrl;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TranscriptionResponse> transcribe(
            @RequestParam("audio") MultipartFile audioFile) {

        TranscriptionResponse response = new TranscriptionResponse();

        if (audioFile.isEmpty()) {
            response.setError("Audio file is empty");
            return ResponseEntity.badRequest().body(response);
        }

        Path tempFilePath = null;
        try {
            // 1. Save uploaded file to temp
            tempFilePath = Files.createTempFile("upload-", audioFile.getOriginalFilename());
            audioFile.transferTo(tempFilePath.toFile());

            // 2. Build multipart request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            FileSystemResource fileResource = new FileSystemResource(tempFilePath.toFile());
            body.add("audio", fileResource);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            // 3. Call Python service
            log.info("Forwarding audio to transcription service: {}", transcriptionUrl);
            ResponseEntity<TranscriptionResponse> serviceResponse = restTemplate.postForEntity(
                    transcriptionUrl, requestEntity, TranscriptionResponse.class);

            if (serviceResponse.getStatusCode() == HttpStatus.OK) {
                TranscriptionResponse serviceResp = serviceResponse.getBody();

                if (serviceResp == null) {
                    response.setError("Empty response from transcription service");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }

                if (serviceResp.getError() != null) {
                    response.setError("Transcription service error: " + serviceResp.getError());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }

                String transcription = serviceResp.getTranscription();
                if (transcription == null || transcription.isBlank()) {
                    response.setError("Transcription is empty");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }

                response.setTranscription(transcription);
                log.info("Transcription successful: {}", transcription);

                return ResponseEntity.ok(response);

            } else {
                response.setError("Transcription service returned: " + serviceResponse.getStatusCode());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

        } catch (Exception e) {
            log.error("Transcription failed", e);
            response.setError("Server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);

        } finally {
            // 5. Always clean up temp file
            if (tempFilePath != null) {
                try {
                    Files.deleteIfExists(tempFilePath);
                } catch (Exception e) {
                    log.warn("Failed to delete temp file: {}", tempFilePath, e);
                }
            }
        }
    }
}
