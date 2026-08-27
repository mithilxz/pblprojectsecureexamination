package com.exam.lifecycle.dto.exam;

import com.exam.lifecycle.domain.entity.ExamStatus;

import java.time.LocalDateTime;

public class ExaminationResponse {

    private Long id;
    private String title;
    private String courseCode;
    private Long questionPaperId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double centerLatitude;
    private double centerLongitude;
    private double allowedRadiusMeters;
    private ExamStatus status;
    private LocalDateTime createdAt;
    private int thresholdK;
    private int totalSharesN;

    public ExaminationResponse() {
    }

    public ExaminationResponse(Long id, String title, String courseCode, Long questionPaperId,
                               LocalDateTime startTime, LocalDateTime endTime, double centerLatitude,
                               double centerLongitude, double allowedRadiusMeters, ExamStatus status,
                               LocalDateTime createdAt, int thresholdK, int totalSharesN) {
        this.id = id;
        this.title = title;
        this.courseCode = courseCode;
        this.questionPaperId = questionPaperId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.centerLatitude = centerLatitude;
        this.centerLongitude = centerLongitude;
        this.allowedRadiusMeters = allowedRadiusMeters;
        this.status = status;
        this.createdAt = createdAt;
        this.thresholdK = thresholdK;
        this.totalSharesN = totalSharesN;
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

    public double getCenterLatitude() {
        return centerLatitude;
    }

    public void setCenterLatitude(double centerLatitude) {
        this.centerLatitude = centerLatitude;
    }

    public double getCenterLongitude() {
        return centerLongitude;
    }

    public void setCenterLongitude(double centerLongitude) {
        this.centerLongitude = centerLongitude;
    }

    public double getAllowedRadiusMeters() {
        return allowedRadiusMeters;
    }

    public void setAllowedRadiusMeters(double allowedRadiusMeters) {
        this.allowedRadiusMeters = allowedRadiusMeters;
    }

    public ExamStatus getStatus() {
        return status;
    }

    public void setStatus(ExamStatus status) {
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
}
