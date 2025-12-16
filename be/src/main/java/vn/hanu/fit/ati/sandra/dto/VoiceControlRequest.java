package vn.hanu.fit.ati.sandra.dto;

import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;

public record VoiceControlRequest(
        @NotNull(message = "Audio file is required")
        MultipartFile audio,

        @NotNull(message = "Context is required for action routing")
        @Valid
        ControlContext context
) {}
