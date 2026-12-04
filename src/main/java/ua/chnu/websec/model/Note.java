package ua.chnu.websec.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

/** A note. Spring Data JPA auditing fills the created/modified fields automatically. */
@Entity
@EntityListeners(AuditingEntityListener.class)
public class Note {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 2000)
    private String content;

    @CreatedBy @Column(updatable = false) private String createdBy;
    @CreatedDate @Column(updatable = false) private Instant createdDate;
    @LastModifiedBy private String lastModifiedBy;
    @LastModifiedDate private Instant lastModifiedDate;

    public Note() {}
    public Note(String title, String content) { this.title = title; this.content = content; }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedDate() { return createdDate; }
    public String getLastModifiedBy() { return lastModifiedBy; }
    public Instant getLastModifiedDate() { return lastModifiedDate; }
}
