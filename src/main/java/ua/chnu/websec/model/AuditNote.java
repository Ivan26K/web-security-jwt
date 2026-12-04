package ua.chnu.websec.model;

import jakarta.persistence.*;
import java.time.Instant;

/** One audit record: who did what with which note and when. */
@Entity
public class AuditNote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String action;      // CREATE, READ, UPDATE, DELETE, ACCESS_DENIED, LOGIN
    private Long noteId;
    private String details;
    private Instant timestamp;

    public AuditNote() {}
    public AuditNote(String username, String action, Long noteId, String details) {
        this.username = username; this.action = action; this.noteId = noteId;
        this.details = details; this.timestamp = Instant.now();
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public Long getNoteId() { return noteId; }
    public String getDetails() { return details; }
    public Instant getTimestamp() { return timestamp; }
}
