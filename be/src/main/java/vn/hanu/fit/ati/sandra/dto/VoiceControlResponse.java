package vn.hanu.fit.ati.sandra.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record VoiceControlResponse(
        UUID noteId,
        String instruction,
        String summary,
        UUID scheduleId,
        LocalDateTime reminderTime,
        String status
) {}
