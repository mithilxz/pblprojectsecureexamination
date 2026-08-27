package com.exam.lifecycle.dto.paper;

import java.time.LocalDateTime;

public class SecretShareSummaryDto {

    private Long id;
    private int shareIndex;
    private String assignedAdminUsername;
    private LocalDateTime createdAt;

    public SecretShareSummaryDto() {
    }

    public SecretShareSummaryDto(Long id, int shareIndex, String assignedAdminUsername, LocalDateTime createdAt) {
        this.id = id;
        this.shareIndex = shareIndex;
        this.assignedAdminUsername = assignedAdminUsername;
        this.createdAt = createdAt;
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
}
