package com.exam.lifecycle.service;

import com.exam.lifecycle.crypto.dto.SecretShareDto;
import com.exam.lifecycle.crypto.service.AesCryptoService;
import com.exam.lifecycle.crypto.service.ShamirSecretSharingService;
import com.exam.lifecycle.domain.entity.*;
import com.exam.lifecycle.dto.reconstruct.ExecuteReconstructionRequest;
import com.exam.lifecycle.dto.reconstruct.ReconstructionResultResponse;
import com.exam.lifecycle.dto.reconstruct.SubmitShareRequest;
import com.exam.lifecycle.repository.ExaminationRepository;
import com.exam.lifecycle.repository.ReconstructionRequestRepository;
import com.exam.lifecycle.repository.SubmittedShareRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReconstructionService {

    private final ExaminationRepository examRepository;
    private final ReconstructionRequestRepository requestRepository;
    private final SubmittedShareRepository shareRepository;
    private final GeofenceService geofenceService;
    private final ExaminationScheduleService scheduleService;
    private final AesCryptoService aesCryptoService;
    private final ShamirSecretSharingService shamirService;

    @Autowired
    public ReconstructionService(ExaminationRepository examRepository,
                                 ReconstructionRequestRepository requestRepository,
                                 SubmittedShareRepository shareRepository,
                                 GeofenceService geofenceService,
                                 ExaminationScheduleService scheduleService,
                                 AesCryptoService aesCryptoService,
                                 ShamirSecretSharingService shamirService) {
        this.examRepository = examRepository;
        this.requestRepository = requestRepository;
        this.shareRepository = shareRepository;
        this.geofenceService = geofenceService;
        this.scheduleService = scheduleService;
        this.aesCryptoService = aesCryptoService;
        this.shamirService = shamirService;
    }

    /**
     * Submits an administrator share for an examination reconstruction request.
     */
    @Transactional
    public void submitShare(SubmitShareRequest dto, String adminUsername) {
        Examination exam = examRepository.findById(dto.getExaminationId())
                .orElseThrow(() -> new IllegalArgumentException("Examination not found with ID: " + dto.getExaminationId()));

        ReconstructionRequest req = requestRepository.findByExaminationId(exam.getId())
                .orElseGet(() -> requestRepository.save(new ReconstructionRequest(exam, adminUsername)));

        // Prevent duplicate share submission by same admin
        boolean alreadySubmitted = req.getSubmittedShares().stream()
                .anyMatch(s -> s.getSubmittedByAdminUsername().equals(adminUsername) || s.getShareIndex() == dto.getShareIndex());

        if (alreadySubmitted) {
            throw new IllegalArgumentException("Share index or submission from admin " + adminUsername + " already exists for this exam");
        }

        SubmittedShare share = new SubmittedShare(dto.getShareIndex(), dto.getShareValue(), adminUsername);
        req.addSubmittedShare(share);
        requestRepository.save(req);
    }

    /**
     * Executes multi-factor security verification engine to reconstruct the AES key and decrypt the paper.
     */
    @Transactional
    public ReconstructionResultResponse executeReconstruction(ExecuteReconstructionRequest requestDto, String controllerUsername) {
        Examination exam = examRepository.findById(requestDto.getExaminationId())
                .orElseThrow(() -> new IllegalArgumentException("Examination not found with ID: " + requestDto.getExaminationId()));

        ReconstructionRequest req = requestRepository.findByExaminationId(exam.getId())
                .orElseThrow(() -> new IllegalArgumentException("No reconstruction request or submitted shares found for examination ID: " + requestDto.getExaminationId()));

        req.setRequestedByUsername(controllerUsername);
        req.setUserLatitude(requestDto.getUserLatitude());
        req.setUserLongitude(requestDto.getUserLongitude());

        EncryptedPaper encPaper = exam.getQuestionPaper().getEncryptedPaper();
        int thresholdK = encPaper.getThresholdK();
        int totalN = encPaper.getTotalSharesN();
        int sharesSubmitted = req.getSubmittedShares().size();

        // 1. Time Window Verification
        LocalDateTime now = LocalDateTime.now();
        boolean timeValid = scheduleService.isTimeWindowValid(exam, now);

        // 2. Geofence Verification
        double distanceMeters = geofenceService.calculateDistanceMeters(
                requestDto.getUserLatitude(),
                requestDto.getUserLongitude(),
                exam.getCenterLatitude(),
                exam.getCenterLongitude()
        );
        boolean geofenceValid = distanceMeters <= exam.getAllowedRadiusMeters();

        // 3. Threshold Verification
        boolean thresholdValid = sharesSubmitted >= thresholdK;

        // Check if ANY required condition failed
        if (!timeValid) {
            req.setStatus("DENIED");
            req.setFailureReason("TIME_WINDOW_VIOLATION: Attempt outside authorized schedule (" + exam.getStartTime() + " to " + exam.getEndTime() + ")");
            requestRepository.save(req);
            return ReconstructionResultResponse.denied(req.getFailureReason(), false, geofenceValid, sharesSubmitted, thresholdK, distanceMeters);
        }

        if (!geofenceValid) {
            req.setStatus("DENIED");
            req.setFailureReason("GEOFENCE_VIOLATION: User location is " + String.format("%.1f", distanceMeters) + "m away (max allowed: " + exam.getAllowedRadiusMeters() + "m)");
            requestRepository.save(req);
            return ReconstructionResultResponse.denied(req.getFailureReason(), true, false, sharesSubmitted, thresholdK, distanceMeters);
        }

        if (!thresholdValid) {
            req.setStatus("DENIED");
            req.setFailureReason("THRESHOLD_VIOLATION: Insufficient shares. Submitted: " + sharesSubmitted + ", Required threshold k: " + thresholdK);
            requestRepository.save(req);
            return ReconstructionResultResponse.denied(req.getFailureReason(), true, true, sharesSubmitted, thresholdK, distanceMeters);
        }

        // ALL 5 SECURITY CONDITIONS SATISFIED -> PROCEED WITH RECONSTRUCTION & DECRYPTION
        byte[] reconstructedAesKey = null;
        try {
            List<SecretShareDto> shareDtos = req.getSubmittedShares().stream()
                    .map(s -> new SecretShareDto(s.getShareIndex(), s.getShareValue(), thresholdK, totalN))
                    .collect(Collectors.toList());

            // Reconstruct AES Key
            reconstructedAesKey = shamirService.reconstructSecret(shareDtos, thresholdK);

            // Decrypt Question Paper
            byte[] decryptedBytes = aesCryptoService.decrypt(
                    encPaper.getCiphertext(),
                    encPaper.getIv(),
                    reconstructedAesKey
            );

            String decryptedContent = new String(decryptedBytes, StandardCharsets.UTF_8);

            req.setStatus("SUCCESS");
            req.setFailureReason(null);
            req.setReconstructedContent(decryptedContent);
            exam.setStatus(ExamStatus.RECONSTRUCTED);

            examRepository.save(exam);
            requestRepository.save(req);

            return ReconstructionResultResponse.success(decryptedContent, sharesSubmitted, thresholdK, distanceMeters);

        } finally {
            if (reconstructedAesKey != null) {
                Arrays.fill(reconstructedAesKey, (byte) 0);
            }
        }
    }
}
