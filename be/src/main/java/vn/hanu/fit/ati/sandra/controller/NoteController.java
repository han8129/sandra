package vn.hanu.fit.ati.sandra.controller;

import org.springframework.beans.factory.annotation.Autowired;
import vn.hanu.fit.ati.sandra.entity.Note;
import vn.hanu.fit.ati.sandra.service.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    @PostMapping
    public ResponseEntity<Note> create(@RequestBody String text) {
        Note note = noteService.create(text);
        return ResponseEntity.ok(note);
    }

    @GetMapping("/query")
    public ResponseEntity<String> query(@RequestParam("query") String query) {
        String response = noteService.query(query);
        return ResponseEntity.ok(response);
    }

    @Autowired
    private NoteService noteService;
}
