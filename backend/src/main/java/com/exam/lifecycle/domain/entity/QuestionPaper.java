package com.exam.lifecycle.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "question_papers")
public class QuestionPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "course_code", nullable = false, length = 50)
    private String courseCode;

    @Column(name = "created_by_username", nullable = false, length = 50)
    private String createdByUsername;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private PaperStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "encrypted_paper_id", nullable = false)
    private EncryptedPaper encryptedPaper;

    public QuestionPaper() {
        this.createdAt = LocalDateTime.now();
        this.status = PaperStatus.ENCRYPTED_SHARES_DISTRIBUTED;
    }

    public QuestionPaper(String title, String courseCode, String createdByUsername, EncryptedPaper encryptedPaper) {
        this.title = title;
        this.courseCode = courseCode;
        this.createdByUsername = createdByUsername;
        this.encryptedPaper = encryptedPaper;
        this.status = PaperStatus.ENCRYPTED_SHARES_DISTRIBUTED;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    public PaperStatus getStatus() {
        return status;
    }

    public void setStatus(PaperStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public EncryptedPaper getEncryptedPaper() {
        return encryptedPaper;
    }

    public void setEncryptedPaper(EncryptedPaper encryptedPaper) {
        this.encryptedPaper = encryptedPaper;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuestionPaper paper = (QuestionPaper) o;
        return Objects.equals(id, paper.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
