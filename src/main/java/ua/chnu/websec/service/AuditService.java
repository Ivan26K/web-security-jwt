package ua.chnu.websec.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ua.chnu.websec.model.AuditNote;
import ua.chnu.websec.repo.AuditNoteRepository;

@Service
public class AuditService {
    private final AuditNoteRepository repo;
    public AuditService(AuditNoteRepository repo) { this.repo = repo; }

    public void log(String action, Long noteId, String details) {
        log(currentUser(), action, noteId, details);
    }
    public void log(String username, String action, Long noteId, String details) {
        repo.save(new AuditNote(username, action, noteId, details));
    }
    public static String currentUser() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null || !a.isAuthenticated() ? "system" : a.getName();
    }
}
