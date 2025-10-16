package vn.hanu.fit.ati.sandra.repository;

import vn.hanu.fit.ati.sandra.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface NoteRepository extends JpaRepository<Note, UUID> {
}
