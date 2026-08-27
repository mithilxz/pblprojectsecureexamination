package com.exam.lifecycle.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "encrypted_papers")
public class EncryptedPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ciphertext", nullable = false, columnDefinition = "BYTEA")
    private byte[] ciphertext;

    @Column(name = "iv", nullable = false, columnDefinition = "BYTEA")
    private byte[] iv;

    @Column(name = "threshold_k", nullable = false)
    private int thresholdK;

    @Column(name = "total_shares_n", nullable = false)
    private int totalSharesN;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "encryptedPaper", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SecretShare> shares = new ArrayList<>();

    public EncryptedPaper() {
        this.createdAt = LocalDateTime.now();
    }

    public EncryptedPaper(byte[] ciphertext, byte[] iv, int thresholdK, int totalSharesN) {
        this.ciphertext = ciphertext != null ? ciphertext.clone() : null;
        this.iv = iv != null ? iv.clone() : null;
        this.thresholdK = thresholdK;
        this.totalSharesN = totalSharesN;
        this.createdAt = LocalDateTime.now();
    }

    public void addShare(SecretShare share) {
        shares.add(share);
        share.setEncryptedPaper(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public byte[] getCiphertext() {
        return ciphertext != null ? ciphertext.clone() : null;
    }

    public void setCiphertext(byte[] ciphertext) {
        this.ciphertext = ciphertext != null ? ciphertext.clone() : null;
    }

    public byte[] getIv() {
        return iv != null ? iv.clone() : null;
    }

    public void setIv(byte[] iv) {
        this.iv = iv != null ? iv.clone() : null;
    }

    public int getThresholdK() {
        return thresholdK;
    }

    public void setThresholdK(int thresholdK) {
        this.thresholdK = thresholdK;
    }

    public int getTotalSharesN() {
        return totalSharesN;
    }

    public void setTotalSharesN(int totalSharesN) {
        this.totalSharesN = totalSharesN;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SecretShare> getShares() {
        return shares;
    }

    public void setShares(List<SecretShare> shares) {
        this.shares = shares;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EncryptedPaper paper = (EncryptedPaper) o;
        return Objects.equals(id, paper.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
