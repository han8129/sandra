package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import vn.hanu.fit.ati.sandra.validation.FutureOrPresentLocalDateTime;
import java.time.LocalDateTime;

public record ScheduleCreateRequest(
        @NotBlank(message = "Title is required") String title,
        String description,

        @NotNull(message = "Reminder time is required")
        @FutureOrPresentLocalDateTime
        LocalDateTime reminderTime
) {}
