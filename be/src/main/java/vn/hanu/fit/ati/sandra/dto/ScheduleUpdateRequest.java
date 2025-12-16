package vn.hanu.fit.ati.sandra.dto;

import jakarta.validation.constraints.NotBlank;
import vn.hanu.fit.ati.sandra.validation.FutureOrPresentLocalDateTime;
import java.time.LocalDateTime;

public record ScheduleUpdateRequest(
        @NotBlank(message = "Title is required") String title,
        String description,

        @FutureOrPresentLocalDateTime(message = "Reminder time cannot be in the past")
        LocalDateTime reminderTime
) {}
