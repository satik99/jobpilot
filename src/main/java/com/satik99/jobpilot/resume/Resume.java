package com.satik99.jobpilot.resume;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "resumes")
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false) private Long userId;
    @Column(nullable = false) private String title;
    @Column(name = "file_name", nullable = false) private String fileName;
    @Column(nullable = false, columnDefinition = "text") private String content;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected Resume() {}

    public Resume(Long userId, String title, String fileName, String content) {
        this.userId = userId;
        this.title = title;
        this.fileName = fileName;
        this.content = content;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getFileName() { return fileName; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}