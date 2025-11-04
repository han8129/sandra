package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.entity.Summary;
import vn.hanu.fit.ati.sandra.service.SummaryService;
import vn.hanu.fit.ati.sandra.dto.CreateSummaryRequest;
import vn.hanu.fit.ati.sandra.dto.UpdateSummaryRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/summaries")
public class SummaryController {

    private final SummaryService service;

    public SummaryController(SummaryService service) {
        this.service = service;
    }

    /** GET /api/summaries?page=0&size=10 */
    @GetMapping
    public Page<Summary> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.getAll(PageRequest.of(page, size));
    }

    @PostMapping
    public ResponseEntity<Summary> create(@Valid @RequestBody CreateSummaryRequest req) {
        Summary summary = service.createSummary(req.noteId(), req.summary());
        return ResponseEntity
                .created(URI.create("/api/summaries/" + summary.getId()))
                .body(summary);
    }

    @GetMapping("/{id}")
    public Summary get(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public Summary update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSummaryRequest req) {
        return service.update(id, req.summary());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
