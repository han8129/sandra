package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public record ScheduleUpdateRequest(
        @NotBlank String title,
        String description,
        LocalDateTime reminderTime
) {}
