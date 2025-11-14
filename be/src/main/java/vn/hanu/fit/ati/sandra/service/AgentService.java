package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.AgentNoteEditResponse;
import vn.hanu.fit.ati.sandra.dto.AgentScheduleBriefResponse;
import lombok.extern.slf4j.Slf4j;
import vn.hanu.fit.ati.sandra.entity.Note;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import vn.hanu.fit.ati.sandra.entity.Schedule;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AgentService {
    public String editNote(Note note, String instruction) {
        String prompt = instruction + "\n\nOriginal note:\n" + note.getContent();

        String edited = chatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();

        return edited;
    }

    public AgentScheduleBriefResponse briefSchedules(LocalDateTime start, LocalDateTime end) {
        List<Schedule> schedules = scheduleService.getAllBetween(start, end);

        String eventList = schedules.stream()
                .map(s -> "- " + s.getTitle() + " at " + s.getReminderTime())
                .collect(Collectors.joining("\n"));

        String prompt = """
                Summarize the following schedule in 2-3 short sentences.
                Focus on key events and timing.

                Events:
                %s
                """.formatted(eventList);

        String summary = chatClient.prompt()
                .user(prompt)
                .call()
                .content()
                .trim();

        List<AgentScheduleBriefResponse.ScheduleItem> items = schedules.stream()
                .map(s -> new AgentScheduleBriefResponse.ScheduleItem(
                        s.getTitle(), s.getReminderTime(), s.getDescription()))
                .toList();

        return new AgentScheduleBriefResponse(start, end, items, summary);
    }

    @Autowired private ChatClient chatClient;
    @Autowired private NoteService noteService;
    @Autowired private ScheduleService scheduleService;
}
