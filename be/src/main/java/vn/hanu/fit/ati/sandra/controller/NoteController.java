package vn.hanu.fit.ati.sandra.controller;

import org.springframework.beans.factory.annotation.Autowired;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.service.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import vn.hanu.fit.ati.sandra.dto.CreateNoteRequest;
import org.springframework.web.bind.annotation.*;
import vn.hanu.fit.ati.sandra.repository.NoteRepository;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import javax.validation.Valid;
import java.net.URI;

@RestController
@RequestMapping("/api/notes")
@Validated
public class NoteController {
    @GetMapping
    public ResponseEntity<List<Note>> getAll(
            @RequestParam(required = false) LocalDateTime createdAfter,
            @RequestParam(required = false) LocalDateTime updatedAfter) {
        if (createdAfter != null) {
            var list =  noteRepository.findByCreatedAtAfter(createdAfter);
            return ResponseEntity.ok(list);
        }
        if (updatedAfter != null) {
            var list = noteRepository.findByUpdatedAtAfter(updatedAfter);
            return ResponseEntity.ok(list);
        }

        var list = noteRepository.findAll();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getById(@PathVariable UUID id) {
        return noteRepository.findById(id)
                .map(note -> ResponseEntity.ok(note))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> update(@PathVariable UUID id, @RequestBody String newContent) {
        return noteRepository.findById(id)
                .map(note -> {
                    note.setContent(newContent);
                    note.setUpdatedAt(LocalDateTime.now());
                    Note updatedNote = noteRepository.save(note);
                    return ResponseEntity.ok(updatedNote);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Note> create(@Valid @RequestBody CreateNoteRequest data) {
        Note note = noteService.create(data.getContent());
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(note.getId())
            .toUri();

        // Return a ResponseEntity with status 201 Created,
        // the location header pointing to the new resource, and the resource in the body.
        return ResponseEntity.created(location).body(note);
    }

    @GetMapping("/query")
    public ResponseEntity<String> query(@RequestParam("query") String query) {
        String response = noteService.query(query);
        return ResponseEntity.ok(response);
    }

    @Autowired
    private NoteService noteService;

    @Autowired
    private NoteRepository noteRepository;
}
