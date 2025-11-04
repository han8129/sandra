package vn.hanu.fit.ati.sandra.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.hanu.fit.ati.sandra.entity.Schedule;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {
    List<Schedule> findByReminderTimeBefore(LocalDateTime now);
    List<Schedule> findByReminderTimeBetween(LocalDateTime start, LocalDateTime end);
}
