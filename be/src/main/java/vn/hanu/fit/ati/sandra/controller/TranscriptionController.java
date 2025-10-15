package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.TranscriptionResponse;
import org.springframework.beans.factory.annotation.Value;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.service.NoteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;

@RestController
@RequestMapping("/api/transcribe")
@Slf4j
public class TranscriptionController {
    @Autowired
    private NoteService noteService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${service.transcription.url}")
    private String transcriptionUrl;

    @PostMapping
    public ResponseEntity<Note> transcribe(@RequestParam("audio") MultipartFile audioFile) {
        try {
            // Prepare request to transcription service
            HttpHeaders headers = new HttpHeaders();
            Path tempFilePath = Files.createTempFile("forward-temp-", audioFile.getOriginalFilename());
            File tempFile = tempFilePath.toFile();

            // The most efficient way to get the MultipartFile contents to a File
            audioFile.transferTo(tempFile);
            
            // --- 1. The File Part ---
            FileSystemResource fileResource = new FileSystemResource(tempFile);

            HttpHeaders filePartHeaders = new HttpHeaders();
            // Set the Content-Type for this *part*
            filePartHeaders.setContentType(MediaType.parseMediaType(audioFile.getContentType()));

            // Specify the Content-Disposition (Crucial for the target service to get the filename)
            filePartHeaders.add(HttpHeaders.CONTENT_DISPOSITION, 
                                "form-data; name=\"audio\"; filename=\"" + audioFile.getOriginalFilename() + "\"");

            HttpEntity<FileSystemResource> filePart = new HttpEntity<>(fileResource, filePartHeaders);


            headers.setContentType(MediaType.MULTIPART_FORM_DATA);


            // --- 2. The Request Body (MultiValueMap) ---
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("audio", filePart); // "file" is the name of the file field on the target service

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(this.transcriptionUrl, requestEntity, String.class);

            if (response.getStatusCode() == HttpStatus.OK) {
                // Parse JSON response
                TranscriptionResponse transcriptionResponse = objectMapper.readValue(response.getBody(), TranscriptionResponse.class);

                if (transcriptionResponse.getError() != null) {
                    log.error("Transcription service error: {}", transcriptionResponse.getError());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(null);
                }

                String transcription = transcriptionResponse.getTranscription();
                if (transcription == null || transcription.isEmpty()) {
                    log.error("No transcription received from service");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(null);
                }

                log.info("Transcription received: {}", transcription);

                // Save to NoteService
                Note note = noteService.saveAndSummarizeNote(transcription);
                return ResponseEntity.ok(note);
            } else {
                log.error("Transcription service HTTP error: {}", response.getStatusCode());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Transcription failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
