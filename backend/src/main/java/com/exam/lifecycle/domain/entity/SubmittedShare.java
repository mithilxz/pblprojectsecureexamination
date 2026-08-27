package com.exam.lifecycle.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "submitted_shares")
public class SubmittedShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "share_index", nullable = false)
    private int shareIndex;

    @Column(name = "share_value", nullable = false, columnDefinition = "BYTEA")
    private byte[] shareValue;

    @Column(name = "submitted_by_admin_username", nullable = false, length = 50)
    private String submittedByAdminUsername;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reconstruction_request_id", nullable = false)
    private ReconstructionRequest reconstructionRequest;

    public SubmittedShare() {
        this.submittedAt = LocalDateTime.now();
    }

    public SubmittedShare(int shareIndex, byte[] shareValue, String submittedByAdminUsername) {
        this.shareIndex = shareIndex;
        this.shareValue = shareValue != null ? shareValue.clone() : null;
        this.submittedByAdminUsername = submittedByAdminUsername;
        this.submittedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getShareIndex() {
        return shareIndex;
    }

    public void setShareIndex(int shareIndex) {
        this.shareIndex = shareIndex;
    }

    public byte[] getShareValue() {
        return shareValue != null ? shareValue.clone() : null;
    }

    public void setShareValue(byte[] shareValue) {
        this.shareValue = shareValue != null ? shareValue.clone() : null;
    }

    public String getSubmittedByAdminUsername() {
        return submittedByAdminUsername;
    }

    public void setSubmittedByAdminUsername(String submittedByAdminUsername) {
        this.submittedByAdminUsername = submittedByAdminUsername;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public ReconstructionRequest getReconstructionRequest() {
        return reconstructionRequest;
    }

    public void setReconstructionRequest(ReconstructionRequest reconstructionRequest) {
        this.reconstructionRequest = reconstructionRequest;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SubmittedShare share = (SubmittedShare) o;
        return Objects.equals(id, share.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
