package com.exam.lifecycle.dto.paper;

import com.exam.lifecycle.domain.entity.PaperStatus;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionPaperResponse {

    private Long id;
    private String title;
    private String courseCode;
    private String createdByUsername;
    private PaperStatus status;
    private LocalDateTime createdAt;
    private int thresholdK;
    private int totalSharesN;
    private List<SecretShareSummaryDto> shares;

    public QuestionPaperResponse() {
    }

    public QuestionPaperResponse(Long id, String title, String courseCode, String createdByUsername,
                                 PaperStatus status, LocalDateTime createdAt, int thresholdK,
                                 int totalSharesN, List<SecretShareSummaryDto> shares) {
        this.id = id;
        this.title = title;
        this.courseCode = courseCode;
        this.createdByUsername = createdByUsername;
        this.status = status;
        this.createdAt = createdAt;
        this.thresholdK = thresholdK;
        this.totalSharesN = totalSharesN;
        this.shares = shares;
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

    public List<SecretShareSummaryDto> getShares() {
        return shares;
    }

    public void setShares(List<SecretShareSummaryDto> shares) {
        this.shares = shares;
    }
}
