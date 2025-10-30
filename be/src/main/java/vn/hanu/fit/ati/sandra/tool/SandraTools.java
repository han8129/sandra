package vn.hanu.fit.ati.sandra.tool;

import vn.hanu.fit.ati.sandra.entity.*;
import vn.hanu.fit.ati.sandra.service.*;
import org.springframework.ai.chat.tools.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class SandraTools {

    @Autowired private NoteService noteService;
    @Autowired private SummaryService summaryService;
    @Autowired private ScheduleService scheduleService;

    @Tool(name = "create_note", description = "Create a personal note from voice input")
    public UUID createNote(String content) {
        Note note = noteService.create(new NoteCreateRequest(content));
        return note.getId();
    }

    @Tool(name = "create_schedule", description = """
        Create a reminder. Extract title and reminder time from text.
        Time format: 'at 3 PM', 'tomorrow 9am', 'Nov 5 at 2:30pm'
        """)
    public UUID createSchedule(String title, LocalDateTime reminderTime) {
        ScheduleCreateRequest req = new ScheduleCreateRequest(title, null, reminderTime);
        Schedule s = scheduleService.create(req);
        return s.getId();
    }

    @Tool(name = "summarize_note", description = "Generate a short summary of a note")
    public String summarizeNote(UUID noteId) {
        return summaryService.createSummaryFromLLM(noteId, "Summarize in 20 words or less");
    }
}
