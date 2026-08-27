package com.exam.lifecycle.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "reconstruction_requests")
public class ReconstructionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "examination_id", nullable = false)
    private Examination examination;

    @Column(name = "requested_by_username", nullable = false, length = 50)
    private String requestedByUsername;

    @Column(name = "user_latitude")
    private Double userLatitude;

    @Column(name = "user_longitude")
    private Double userLongitude;

    @Column(nullable = false, length = 30)
    private String status; // PENDING, SUCCESS, DENIED

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "reconstructed_content", columnDefinition = "TEXT")
    private String reconstructedContent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "reconstructionRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SubmittedShare> submittedShares = new ArrayList<>();

    public ReconstructionRequest() {
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public ReconstructionRequest(Examination examination, String requestedByUsername) {
        this.examination = examination;
        this.requestedByUsername = requestedByUsername;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    public void addSubmittedShare(SubmittedShare share) {
        submittedShares.add(share);
        share.setReconstructionRequest(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Examination getExamination() {
        return examination;
    }

    public void setExamination(Examination examination) {
        this.examination = examination;
    }

    public String getRequestedByUsername() {
        return requestedByUsername;
    }

    public void setRequestedByUsername(String requestedByUsername) {
        this.requestedByUsername = requestedByUsername;
    }

    public Double getUserLatitude() {
        return userLatitude;
    }

    public void setUserLatitude(Double userLatitude) {
        this.userLatitude = userLatitude;
    }

    public Double getUserLongitude() {
        return userLongitude;
    }

    public void setUserLongitude(Double userLongitude) {
        this.userLongitude = userLongitude;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public String getReconstructedContent() {
        return reconstructedContent;
    }

    public void setReconstructedContent(String reconstructedContent) {
        this.reconstructedContent = reconstructedContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<SubmittedShare> getSubmittedShares() {
        return submittedShares;
    }

    public void setSubmittedShares(List<SubmittedShare> submittedShares) {
        this.submittedShares = submittedShares;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReconstructionRequest request = (ReconstructionRequest) o;
        return Objects.equals(id, request.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
