// src/main/java/vn/hanu/fit/ati/sandra/controller/NoteController.java
package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.NoteCreateRequest;
import vn.hanu.fit.ati.sandra.dto.NoteUpdateRequest;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private NoteService service;  // ← Autowired field

    // GET /api/notes?page=0&size=10
    @GetMapping
    public Page<Note> getAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.getAll(PageRequest.of(page, size));
    }

    // POST /api/notes
    @PostMapping
    public ResponseEntity<Note> create(@Valid @RequestBody NoteCreateRequest req) {
        Note note = service.create(req);
        return ResponseEntity
                .created(URI.create("/api/notes/" + note.getId()))
                .body(note);
    }

    // GET /api/notes/{id}
    @GetMapping("/{id}")
    public Note get(@PathVariable(name = "id") UUID id) {
        return service.getById(id);
    }

    // PUT /api/notes/{id}
    @PutMapping("/{id}")
    public Note update(@PathVariable(name = "id") UUID id,
                       @Valid @RequestBody NoteUpdateRequest req) {
        return service.update(id, req);
    }

    // DELETE /api/notes/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(name = "id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
