package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.dto.ScheduleCreateRequest;
import vn.hanu.fit.ati.sandra.dto.ScheduleUpdateRequest;
import vn.hanu.fit.ati.sandra.entity.Schedule;
import vn.hanu.fit.ati.sandra.repository.ScheduleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class ScheduleService {

    private final ScheduleRepository repo;

    public ScheduleService(ScheduleRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Schedule create(ScheduleCreateRequest req) {
        Schedule s = new Schedule();
        s.setTitle(req.title());
        s.setDescription(req.description());
        s.setReminderTime(req.reminderTime());
        return repo.save(s);
    }

    public Page<Schedule> getAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Schedule getById(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found: " + id));
    }

    @Transactional
    public Schedule update(UUID id, ScheduleUpdateRequest req) {
        Schedule s = getById(id);
        s.setTitle(req.title());
        s.setDescription(req.description());
        if (req.reminderTime() != null) {
            s.setReminderTime(req.reminderTime());
        }
        return repo.save(s);
    }

    @Transactional
    public void delete(UUID id) {
        Schedule s = getById(id);
        repo.delete(s);
    }

    public List<Schedule> getAllBetween(LocalDateTime start, LocalDateTime end) {
        return repo.findByReminderTimeBetween(start, end);
    }
}
