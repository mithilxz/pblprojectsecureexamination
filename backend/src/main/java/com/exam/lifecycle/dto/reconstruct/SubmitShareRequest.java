package com.exam.lifecycle.dto.reconstruct;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class SubmitShareRequest {

    @NotNull(message = "Examination ID is required")
    private Long examinationId;

    @Min(value = 1, message = "Share index must be positive")
    private int shareIndex;

    @NotEmpty(message = "Share value byte array is required")
    private byte[] shareValue;

    public SubmitShareRequest() {
    }

    public SubmitShareRequest(Long examinationId, int shareIndex, byte[] shareValue) {
        this.examinationId = examinationId;
        this.shareIndex = shareIndex;
        this.shareValue = shareValue != null ? shareValue.clone() : null;
    }

    public Long getExaminationId() {
        return examinationId;
    }

    public void setExaminationId(Long examinationId) {
        this.examinationId = examinationId;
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
}
