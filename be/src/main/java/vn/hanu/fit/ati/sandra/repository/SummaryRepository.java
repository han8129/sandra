package vn.hanu.fit.ati.sandra.repository;

import vn.hanu.fit.ati.sandra.entity.Summary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;
import java.util.Optional;

@Repository
public interface SummaryRepository extends JpaRepository<Summary, UUID> {
    Optional<Summary> findByNoteId(UUID noteId);
}
