package com.exam.lifecycle.dto.paper;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CreatePaperRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotBlank(message = "Plaintext paper content is required")
    private String content;

    @Min(value = 1, message = "Threshold k must be at least 1")
    private int thresholdK;

    @Min(value = 1, message = "Total shares n must be at least 1")
    private int totalSharesN;

    @NotEmpty(message = "List of assigned admin usernames is required")
    private List<String> assignedAdminUsernames;

    public CreatePaperRequest() {
    }

    public CreatePaperRequest(String title, String courseCode, String content, int thresholdK, int totalSharesN, List<String> assignedAdminUsernames) {
        this.title = title;
        this.courseCode = courseCode;
        this.content = content;
        this.thresholdK = thresholdK;
        this.totalSharesN = totalSharesN;
        this.assignedAdminUsernames = assignedAdminUsernames;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public List<String> getAssignedAdminUsernames() {
        return assignedAdminUsernames;
    }

    public void setAssignedAdminUsernames(List<String> assignedAdminUsernames) {
        this.assignedAdminUsernames = assignedAdminUsernames;
    }
}
