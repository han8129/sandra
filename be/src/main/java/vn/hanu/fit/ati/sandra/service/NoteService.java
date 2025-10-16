package vn.hanu.fit.ati.sandra.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.entity.Summary;
import org.springframework.transaction.annotation.Transactional;
import vn.hanu.fit.ati.sandra.repository.NoteRepository;
import vn.hanu.fit.ati.sandra.repository.SummaryRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NoteService {
    @Transactional
    public Note create(String text) {
        var note = new Note();
        note.setContent(text);
        note.setCreatedAt(LocalDateTime.now());
        noteRepository.save(note);
        summarize(note);
        return note;
    }

    @Transactional
    public Summary summarize(Note note) {
        var noteId = note.getId();
        log.info("Summarizing for note ID: {}", noteId);
        String prompt = "Summarize the following note in 50 words or less, focusing on key action items: " + note.getContent();
        String summaryText = model.call(prompt);
        Summary summary = new Summary();
        summary.setNote(note);
        summary.setCreatedAt(LocalDateTime.now());
        if (summaryText != null && !summaryText.trim().isEmpty()) {
            summary.setSummary(summaryText);
        } else


{
            log.warn("No summary generated for note ID: {}", noteId);
        }
        summaryRepository.save(summary);
        log.info("Saved summary for note ID: {}", noteId);
        return summary;
    }

    public String query(String query) {
        StringBuilder context = new StringBuilder();
        noteRepository.findAll().forEach(note ->
                context.append(note.getContent()).append("\n"));
        String prompt = "Based on personal notes: " + context + "\nAnswer: " + query;
        return model.call(prompt);
    }

    @Autowired
    private ChatModel model;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private SummaryRepository summaryRepository;
}
