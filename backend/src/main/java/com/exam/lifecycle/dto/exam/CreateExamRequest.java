package com.exam.lifecycle.dto.exam;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class CreateExamRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotNull(message = "Question Paper ID is required")
    private Long questionPaperId;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    @NotNull(message = "Center latitude is required")
    private Double centerLatitude;

    @NotNull(message = "Center longitude is required")
    private Double centerLongitude;

    @Min(value = 1, message = "Allowed radius in meters must be positive")
    private double allowedRadiusMeters;

    public CreateExamRequest() {
    }

    public CreateExamRequest(String title, String courseCode, Long questionPaperId,
                             LocalDateTime startTime, LocalDateTime endTime,
                             Double centerLatitude, Double centerLongitude, double allowedRadiusMeters) {
        this.title = title;
        this.courseCode = courseCode;
        this.questionPaperId = questionPaperId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.centerLatitude = centerLatitude;
        this.centerLongitude = centerLongitude;
        this.allowedRadiusMeters = allowedRadiusMeters;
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

    public Long getQuestionPaperId() {
        return questionPaperId;
    }

    public void setQuestionPaperId(Long questionPaperId) {
        this.questionPaperId = questionPaperId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Double getCenterLatitude() {
        return centerLatitude;
    }

    public void setCenterLatitude(Double centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    public Double getCenterLongitude() {
        return centerLongitude;
    }

    public void setCenterLongitude(Double centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    public double getAllowedRadiusMeters() {
        return allowedRadiusMeters;
    }

    public void setAllowedRadiusMeters(double allowedRadiusMeters) {
        this.allowedRadiusMeters = allowedRadiusMeters;
    }
}
