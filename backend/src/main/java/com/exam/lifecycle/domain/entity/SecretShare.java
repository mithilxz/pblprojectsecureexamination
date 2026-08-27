package com.exam.lifecycle.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "secret_shares")
public class SecretShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "share_index", nullable = false)
    private int shareIndex;

    @Column(name = "share_value", nullable = false, columnDefinition = "BYTEA")
    private byte[] shareValue;

    @Column(name = "assigned_admin_username", nullable = false)
    private String assignedAdminUsername;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encrypted_paper_id", nullable = false)
    private EncryptedPaper encryptedPaper;

    public SecretShare() {
        this.createdAt = LocalDateTime.now();
    }

    public SecretShare(int shareIndex, byte[] shareValue, String assignedAdminUsername) {
        this.shareIndex = shareIndex;
        this.shareValue = shareValue != null ? shareValue.clone() : null;
        this.assignedAdminUsername = assignedAdminUsername;
        this.createdAt = LocalDateTime.now();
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

    public String getAssignedAdminUsername() {
        return assignedAdminUsername;
    }

    public void setAssignedAdminUsername(String assignedAdminUsername) {
        this.assignedAdminUsername = assignedAdminUsername;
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
        SecretShare share = (SecretShare) o;
        return Objects.equals(id, share.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
