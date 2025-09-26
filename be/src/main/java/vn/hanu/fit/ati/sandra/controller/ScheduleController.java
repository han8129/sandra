package vn.hanu.fit.ati.sandra.controller;

import org.springframework.beans.factory.annotation.Autowired;
import vn.hanu.fit.ati.sandra.entity.Schedule;
import vn.hanu.fit.ati.sandra.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {
    @PostMapping
    public ResponseEntity<Schedule> createSchedule(@RequestBody Schedule schedule) {
        Schedule saved = scheduleService.createSchedule(schedule.getTitle(), schedule.getDescription(), schedule.getReminderTime());
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<Schedule>> getSchedules() {
        return ResponseEntity.ok(scheduleService.getUpcomingSchedules());
    }

    @Autowired
    private ScheduleService scheduleService;
}
