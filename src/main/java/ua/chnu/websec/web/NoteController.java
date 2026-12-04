package ua.chnu.websec.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.chnu.websec.model.Note;
import ua.chnu.websec.repo.NoteRepository;
import ua.chnu.websec.service.AuditService;

import java.util.List;

/** CRUD for notes. Access rules are in SecurityConfig: GET=NOTE_READ, POST/PUT=NOTE_WRITE, DELETE=NOTE_DELETE. */
@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository repo;
    private final AuditService audit;

    public NoteController(NoteRepository repo, AuditService audit) { this.repo = repo; this.audit = audit; }

    public record NoteRequest(@NotBlank String title, String content) {}

    @GetMapping
    public List<Note> all() {
        audit.log("READ", null, "List all notes");
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Note one(@PathVariable Long id) {
        Note n = find(id);
        audit.log("READ", id, "Read note '" + n.getTitle() + "'");
        return n;
    }

    @PostMapping
    public ResponseEntity<Note> create(@Valid @RequestBody NoteRequest req) {
        Note n = repo.save(new Note(req.title(), req.content()));
        audit.log("CREATE", n.getId(), "Created note '" + n.getTitle() + "'");
        return ResponseEntity.status(HttpStatus.CREATED).body(n);
    }

    @PutMapping("/{id}")
    public Note update(@PathVariable Long id, @Valid @RequestBody NoteRequest req) {
        Note n = find(id);
        String old = n.getTitle();
        n.setTitle(req.title());
        n.setContent(req.content());
        n = repo.saveAndFlush(n);
        audit.log("UPDATE", id, "Title '" + old + "' -> '" + n.getTitle() + "'");
        return n;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Note n = find(id);
        repo.delete(n);
        audit.log("DELETE", id, "Deleted note '" + n.getTitle() + "'");
        return ResponseEntity.noContent().build();
    }

    private Note find(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Note " + id + " not found"));
    }
}
