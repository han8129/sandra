package vn.hanu.fit.ati.sandra.controller;

import vn.hanu.fit.ati.sandra.dto.ScheduleCreateRequest;
import vn.hanu.fit.ati.sandra.dto.ScheduleUpdateRequest;
import vn.hanu.fit.ati.sandra.entity.Schedule;
import vn.hanu.fit.ati.sandra.service.ScheduleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    private final ScheduleService service;

    public ScheduleController(ScheduleService service) {
        this.service = service;
    }

    // GET /api/schedules?page=0&size=10
    @GetMapping
    public Page<Schedule> getAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return service.getAll(PageRequest.of(page, size));
    }

    // POST /api/schedules  →  { "title": "...", "reminderTime": "2025-11-01T09:30:00" }
    @PostMapping
    public ResponseEntity<Schedule> create(@Valid @RequestBody ScheduleCreateRequest req) {
        Schedule schedule = service.create(req);
        return ResponseEntity
                .created(URI.create("/api/schedules/" + schedule.getId()))
                .body(schedule);
    }

    // GET /api/schedules/{id}
    @GetMapping("{id}")
    public Schedule get(@PathVariable(name = "id") UUID id) {
        return service.getById(id);
    }

    // PUT /api/schedules/{id}
    @PutMapping("/{id}")
    public Schedule update(@PathVariable(name = "id") UUID id,
                           @Valid @RequestBody ScheduleUpdateRequest req) {
        return service.update(id, req);
    }

    // DELETE /api/schedules/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(name = "id") UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
