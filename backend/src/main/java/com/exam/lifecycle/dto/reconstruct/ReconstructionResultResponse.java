package com.exam.lifecycle.dto.reconstruct;

public class ReconstructionResultResponse {

    private boolean success;
    private String status; // SUCCESS or DENIED
    private String message;
    private String decryptedContent;
    private boolean timeValid;
    private boolean geofenceValid;
    private int sharesSubmitted;
    private int thresholdK;
    private Double calculatedDistanceMeters;

    public ReconstructionResultResponse() {
    }

    public ReconstructionResultResponse(boolean success, String status, String message, String decryptedContent,
                                       boolean timeValid, boolean geofenceValid, int sharesSubmitted,
                                       int thresholdK, Double calculatedDistanceMeters) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.decryptedContent = decryptedContent;
        this.timeValid = timeValid;
        this.geofenceValid = geofenceValid;
        this.sharesSubmitted = sharesSubmitted;
        this.thresholdK = thresholdK;
        this.calculatedDistanceMeters = calculatedDistanceMeters;
    }

    public static ReconstructionResultResponse denied(String failureReason, boolean timeValid, boolean geofenceValid,
                                                       int sharesSubmitted, int thresholdK, Double calculatedDistanceMeters) {
        return new ReconstructionResultResponse(
                false,
                "DENIED",
                failureReason,
                null,
                timeValid,
                geofenceValid,
                sharesSubmitted,
                thresholdK,
                calculatedDistanceMeters
        );
    }

    public static ReconstructionResultResponse success(String decryptedContent, int sharesSubmitted, int thresholdK, Double calculatedDistanceMeters) {
        return new ReconstructionResultResponse(
                true,
                "SUCCESS",
                "Question paper successfully reconstructed and decrypted",
                decryptedContent,
                true,
                true,
                sharesSubmitted,
                thresholdK,
                calculatedDistanceMeters
        );
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDecryptedContent() {
        return decryptedContent;
    }

    public void setDecryptedContent(String decryptedContent) {
        this.decryptedContent = decryptedContent;
    }

    public boolean isTimeValid() {
        return timeValid;
    }

    public void setTimeValid(boolean timeValid) {
        this.timeValid = timeValid;
    }

    public boolean isGeofenceValid() {
        return geofenceValid;
    }

    public void setGeofenceValid(boolean geofenceValid) {
        this.geofenceValid = geofenceValid;
    }

    public int getSharesSubmitted() {
        return sharesSubmitted;
    }

    public void setSharesSubmitted(int sharesSubmitted) {
        this.sharesSubmitted = sharesSubmitted;
    }

    public int getThresholdK() {
        return thresholdK;
    }

    public void setThresholdK(int thresholdK) {
        this.thresholdK = thresholdK;
    }

    public Double getCalculatedDistanceMeters() {
        return calculatedDistanceMeters;
    }

    public void setCalculatedDistanceMeters(Double calculatedDistanceMeters) {
        this.calculatedDistanceMeters = calculatedDistanceMeters;
    }
}
