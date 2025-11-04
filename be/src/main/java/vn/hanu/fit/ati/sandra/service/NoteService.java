package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.NoteCreateRequest;
import vn.hanu.fit.ati.sandra.dto.NoteUpdateRequest;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.repository.NoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class NoteService {

    private final NoteRepository repo;

    public NoteService(NoteRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Note create(NoteCreateRequest req) {
        Note note = new Note();
        note.setContent(req.content());
        note.setCreatedAt(LocalDateTime.now());
        return repo.save(note);
    }

    public Page<Note> getAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Note getById(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Note not found: " + id));
    }

    @Transactional
    public Note update(UUID id, NoteUpdateRequest req) {
        Note note = getById(id);
        note.setContent(req.content());
        note.setUpdatedAt(LocalDateTime.now());
        return repo.save(note);
    }

    @Transactional
    public void delete(UUID id) {
        Note note = getById(id);
        repo.delete(note);
    }
}
