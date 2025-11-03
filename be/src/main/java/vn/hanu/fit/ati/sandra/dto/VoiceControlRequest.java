package vn.hanu.fit.ati.sandra.dto;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;

public record VoiceControlRequest(
        @NotNull(message = "Audio file is required")
        MultipartFile audio,

        @NotNull(message = "Context is required for action routing")
        String context
) {}
