package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ScheduleCreateRequest(
        @NotBlank String title,
        String description,
        @NotNull LocalDateTime reminderTime
) {}
