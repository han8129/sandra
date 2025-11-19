package vn.hanu.fit.ati.sandra.dto;

import jakarta.annotation.Nullable;
import java.time.LocalDateTime;
import java.util.UUID;

public record ControlContext(
    @Nullable UUID noteId,
    @Nullable String noteContent,
    @Nullable UUID scheduleId,
    @Nullable String scheduleTitle,
    @Nullable LocalDateTime scheduleTime
) {}
