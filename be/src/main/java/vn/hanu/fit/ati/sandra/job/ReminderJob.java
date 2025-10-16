package vn.hanu.fit.ati.sandra.job;

import vn.hanu.fit.ati.sandra.entity.Schedule;
import vn.hanu.fit.ati.sandra.repository.ScheduleRepository;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class ReminderJob implements Job {
    @Autowired
    private ScheduleRepository scheduleRepository;

    @Override
    public void execute(JobExecutionContext context) {
        LocalDateTime now = LocalDateTime.now();
        List<Schedule> upcomingSchedules = scheduleRepository.findByReminderTimeBefore(now);
        for (Schedule schedule : upcomingSchedules) {
            log.info("Reminder: Schedule '{}' at {} - Description: {}",
                    schedule.getTitle(), schedule.getReminderTime(), schedule.getDescription());
            // Placeholder: Update schedule or mark as notified (extend for MCP)
        }
    }
}
