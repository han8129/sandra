package vn.hanu.fit.ati.sandra.repository;

import vn.hanu.fit.ati.sandra.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NoteRepository extends JpaRepository<Note, UUID> {
    List<Note> findByCreatedAtAfter(LocalDateTime createdAfter);
    List<Note> findByUpdatedAtAfter(LocalDateTime updatedAfter);
}
