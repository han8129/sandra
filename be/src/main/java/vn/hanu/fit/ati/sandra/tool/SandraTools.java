package vn.hanu.fit.ati.sandra.tool;

import vn.hanu.fit.ati.sandra.entity.*;
import vn.hanu.fit.ati.sandra.service.*;
import vn.hanu.fit.ati.sandra.dto.*;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class SandraTools {

    @Autowired private NoteService noteService;
    @Autowired private SummaryService summaryService;
    @Autowired private ScheduleService scheduleService;

    @Tool(name = "create_note", 
          description = "Create a personal note from voice input. Input: content (String – the note text)")
    public UUID createNote(String content) {
        Note note = noteService.create(new NoteCreateRequest(content));
        return note.getId();
    }

    @Tool(name = "create_schedule", 
          description = """
                  Create a reminder. Extract title and reminder time from text.
                  Input:
                    - title: String (e.g., "Call Mom")
                    - reminderTime: String (ISO format, e.g., "2025-11-01T19:00:00")
                  Time formats: 'at 3 PM', 'tomorrow 9am', 'Nov 5 at 2:30pm' – parse to ISO.
                  """)
    public UUID createSchedule(String title, String reminderTime) {  // String for time (parse in impl if needed)
        LocalDateTime parsedTime = LocalDateTime.parse(reminderTime);  // Add parsing logic as needed
        ScheduleCreateRequest req = new ScheduleCreateRequest(title, null, parsedTime);
        Schedule s = scheduleService.create(req);
        return s.getId();
    }

    @Tool(name = "create_summary",
          description = "Create the relationship between a summary and its note. Input: noteId (String UUID), summary (String - the summarized note)")
    public Summary createSummary(String noteId, String summary) {
        UUID id = UUID.fromString(noteId);
        return summaryService.createSummary(id, summary);
    }
}
