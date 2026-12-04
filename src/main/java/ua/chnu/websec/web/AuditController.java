package ua.chnu.websec.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.chnu.websec.model.AuditNote;
import ua.chnu.websec.repo.AuditNoteRepository;

import java.util.List;

/** Audit notes. Only for users with the AUDIT_READ authority (admin). */
@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasAuthority('AUDIT_READ')")
public class AuditController {
    private final AuditNoteRepository repo;
    public AuditController(AuditNoteRepository repo) { this.repo = repo; }

    @GetMapping
    public List<AuditNote> all() { return repo.findAllByOrderByIdDesc(); }

    @GetMapping("/{id}")
    public AuditNote one(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() ->
                new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Audit record " + id + " not found"));
    }

    @GetMapping("/notes/{noteId}")
    public List<AuditNote> byNote(@PathVariable Long noteId) { return repo.findByNoteIdOrderByIdDesc(noteId); }

    @GetMapping("/users/{username}")
    public List<AuditNote> byUser(@PathVariable String username) { return repo.findByUsernameOrderByIdDesc(username); }

    @GetMapping("/actions/{action}")
    public List<AuditNote> byAction(@PathVariable String action) { return repo.findByActionOrderByIdDesc(action.toUpperCase()); }
}
