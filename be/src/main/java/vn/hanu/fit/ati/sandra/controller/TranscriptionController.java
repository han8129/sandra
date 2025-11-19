// src/main/java/vn/hanu/fit/ati/sandra/controller/TranscriptionController.java
package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.TranscriptionResponse;
import vn.hanu.fit.ati.sandra.service.TranscriptionService;
import lombok.extern.slf4j.Slf4j;

import org.hibernate.TransactionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/transcribe")
@Slf4j
public class TranscriptionController {

    @Autowired
    private TranscriptionService transcriptionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TranscriptionResponse> transcribe(
            @RequestParam("audio") MultipartFile audioFile) {
        try {
            String transcription = transcriptionService.transcribe(audioFile);
            return ResponseEntity.ok(new TranscriptionResponse(transcription));
        } catch (Exception e) {
            throw new TransactionException(e.getMessage());
        }
    }
}
