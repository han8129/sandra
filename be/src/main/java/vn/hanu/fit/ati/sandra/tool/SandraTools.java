package vn.hanu.fit.ati.sandra.tool;

import vn.hanu.fit.ati.sandra.entity.*;
import vn.hanu.fit.ati.sandra.service.ScheduleService;
import vn.hanu.fit.ati.sandra.service.NoteService;
import vn.hanu.fit.ati.sandra.service.SummaryService;
import vn.hanu.fit.ati.sandra.service.AgentService;
import vn.hanu.fit.ati.sandra.dto.*;
import vn.hanu.fit.ati.sandra.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class SandraTools {
    @Tool(name = "create_note", 
          description = "Create a personal note")
    public UUID createNote(String content) {
        Note note = noteService.create(new NoteCreateRequest(content));
        return note.getId();
    }

    @Tool(name = "create_schedule", 
          description = """
          Create a reminder. Extract title and reminder time from text.

          Time formats: 'at 3 PM', 'tomorrow 9am', 'Nov 5 at 2:30pm' – parse to ISO.
          """)
    public UUID createSchedule(String title,
                               @ToolParam(description="ISO format string, e.g \"2025-11-01T19:00:00\"") String reminderTime) {  // String for time (parse in impl if needed)
        LocalDateTime parsedTime = LocalDateTime.parse(reminderTime);  // Add parsing logic as needed
        ScheduleCreateRequest req = new ScheduleCreateRequest(title, null, parsedTime);
        Schedule s = scheduleService.create(req);
        return s.getId();
    }

    @Tool(name = "create_summary",
          description = "Create the relationship between a summary and its note")
    public Summary createSummary(String noteId, @ToolParam(description = "The note summary") String summary) {
        UUID id = UUID.fromString(noteId);
        return summaryService.createSummary(id, summary);
    }

    @Tool(name = "suggest_edit",
          description = "Get the edit suggestion for a note given the instruction")
    public String getSuggestion(String noteId, String instruction) {
        UUID id = UUID.fromString(noteId);
        var note = noteService.getById(id);
        return agentService.editNote(note, instruction);
    }

    @Tool(name = "brief_schedules",
          description = "Get brief summary of schedules between start and end time")
    public String briefSchedules(
        @ToolParam(description = "ISO format string") String startDate,
        @ToolParam(description = "ISO format string") String endDate) {
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        return agentService.briefSchedules(start, end).summary();
    }

    private final NoteService noteService;
    private final SummaryService summaryService;
    private final ScheduleService scheduleService;
    private final AgentService agentService;
}
