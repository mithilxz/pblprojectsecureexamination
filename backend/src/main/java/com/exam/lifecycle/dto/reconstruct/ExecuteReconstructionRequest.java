package com.exam.lifecycle.dto.reconstruct;

import jakarta.validation.constraints.NotNull;

public class ExecuteReconstructionRequest {

    @NotNull(message = "Examination ID is required")
    private Long examinationId;

    @NotNull(message = "User latitude is required for geofence validation")
    private Double userLatitude;

    @NotNull(message = "User longitude is required for geofence validation")
    private Double userLongitude;

    public ExecuteReconstructionRequest() {
    }

    public ExecuteReconstructionRequest(Long examinationId, Double userLatitude, Double userLongitude) {
        this.examinationId = examinationId;
        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;
    }

    public Long getExaminationId() {
        return examinationId;
    }

    public void setExaminationId(Long examinationId) {
        this.examinationId = examinationId;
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
}
