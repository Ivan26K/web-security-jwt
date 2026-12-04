package ua.chnu.websec.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.chnu.websec.model.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {}
