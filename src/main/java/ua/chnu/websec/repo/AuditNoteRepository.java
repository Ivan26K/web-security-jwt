package ua.chnu.websec.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chnu.websec.model.AuditNote;

import java.util.List;

public interface AuditNoteRepository extends JpaRepository<AuditNote, Long> {
    List<AuditNote> findAllByOrderByIdDesc();
    List<AuditNote> findByNoteIdOrderByIdDesc(Long noteId);
    List<AuditNote> findByUsernameOrderByIdDesc(String username);
    List<AuditNote> findByActionOrderByIdDesc(String action);
}
