package vn.hanu.fit.ati.sandra.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AgentScheduleBriefResponse(
        LocalDateTime startDate,
        LocalDateTime endDate,
        List<ScheduleItem> events,
        String summary
) {
    public record ScheduleItem(String title, LocalDateTime time, String description) {}
}
