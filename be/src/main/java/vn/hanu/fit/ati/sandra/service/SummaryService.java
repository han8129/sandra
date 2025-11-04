package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.entity.Summary;
import vn.hanu.fit.ati.sandra.repository.NoteRepository;
import vn.hanu.fit.ati.sandra.repository.SummaryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SummaryService {

    private final SummaryRepository summaryRepo;
    private final NoteRepository noteRepo;

    public SummaryService(SummaryRepository summaryRepo,
                          NoteRepository noteRepo) {
        this.summaryRepo = summaryRepo;
        this.noteRepo = noteRepo;
    }

    /** Generate a new summary for a note (called by controller) */
    @Transactional
    public Summary createSummary(UUID noteId, String content) {
        Note note = noteRepo.findById(noteId)
                .orElseThrow(() -> new IllegalArgumentException("Note not found: " + noteId));

        Summary summary = new Summary();
        summary.setNote(note);
        summary.setSummary(content);
        summary.setCreatedAt(LocalDateTime.now());

        return summaryRepo.save(summary);
    }

    public Page<Summary> getAll(Pageable pageable) {
        return summaryRepo.findAll(pageable);
    }

    public Summary getById(UUID id) {
        return summaryRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Summary not found: " + id));
    }

    @Transactional
    public Summary update(UUID id, String newSummary) {
        Summary s = getById(id);
        s.setSummary(newSummary.trim());
        return summaryRepo.save(s);
    }

    @Transactional
    public void delete(UUID id) {
        Summary s = getById(id);
        summaryRepo.delete(s);
    }
}
