package vn.hanu.fit.ati.sandra.service;

import vn.hanu.fit.ati.sandra.entity.Schedule;
import vn.hanu.fit.ati.sandra.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class ScheduleService {
    private final ScheduleRepository scheduleRepository;

    public ScheduleService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public Schedule createSchedule(String title, String description, LocalDateTime reminderTime) {
        Schedule schedule = new Schedule();
        schedule.setTitle(title);
        schedule.setDescription(description);
        schedule.setReminderTime(reminderTime);
        return scheduleRepository.save(schedule);
    }

    public List<Schedule> getUpcomingSchedules() {
        return scheduleRepository.findAll();
    }
}
