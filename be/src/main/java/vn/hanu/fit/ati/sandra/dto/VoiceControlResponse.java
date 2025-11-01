package vn.hanu.fit.ati.sandra.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record VoiceControlResponse(
        UUID noteId,
        String transcription,
        String summary,
        UUID scheduleId,        // null if no time mentioned
        LocalDateTime reminderTime,
        String status
) {}
