package com.exam.lifecycle.reconstruct;

import com.exam.lifecycle.domain.entity.Examination;
import com.exam.lifecycle.domain.entity.QuestionPaper;
import com.exam.lifecycle.domain.entity.SecretShare;
import com.exam.lifecycle.dto.paper.CreatePaperRequest;
import com.exam.lifecycle.dto.paper.QuestionPaperResponse;
import com.exam.lifecycle.dto.reconstruct.ExecuteReconstructionRequest;
import com.exam.lifecycle.dto.reconstruct.ReconstructionResultResponse;
import com.exam.lifecycle.dto.reconstruct.SubmitShareRequest;
import com.exam.lifecycle.repository.ExaminationRepository;
import com.exam.lifecycle.repository.QuestionPaperRepository;
import com.exam.lifecycle.repository.ReconstructionRequestRepository;
import com.exam.lifecycle.service.ExaminationScheduleService;
import com.exam.lifecycle.service.QuestionPaperService;
import com.exam.lifecycle.service.ReconstructionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ReconstructionServiceTest {

    @Autowired
    private QuestionPaperService paperService;

    @Autowired
    private ExaminationScheduleService scheduleService;

    @Autowired
    private ReconstructionService reconstructionService;

    @Autowired
    private QuestionPaperRepository paperRepository;

    @Autowired
    private ExaminationRepository examRepository;

    @Autowired
    private ReconstructionRequestRepository requestRepository;

    private Long examId;
    private QuestionPaper paperEntity;

    // Center coordinates: Bengaluru City Center (12.9716, 77.5946)
    private final double CENTER_LAT = 12.9716;
    private final double CENTER_LNG = 77.5946;
    private final double MAX_RADIUS_METERS = 500.0;

    @BeforeEach
    void setUp() {
        requestRepository.deleteAll();
        examRepository.deleteAll();
        paperRepository.deleteAll();

        // 1. Create and Encrypt Paper (k=3, n=5)
        String originalPaperContent = "CONFIDENTIAL FINAL EXAMINATION 2026\nSubject: Cryptography & Network Security (22CSE71)\nQ1: Formulate Shamir Secret Sharing over GF(256).";
        CreatePaperRequest paperReq = new CreatePaperRequest(
                "CNS Final Exam 2026",
                "22CSE71",
                originalPaperContent,
                3, // k = 3
                5, // n = 5
                List.of("admin_alice", "admin_bob", "admin_charlie", "admin_david", "admin_eve")
        );
        QuestionPaperResponse paperResp = paperService.createAndEncryptPaper(paperReq, "faculty_smith");
        paperEntity = paperRepository.findById(paperResp.getId()).orElseThrow();
    }

    @Test
    @DisplayName("Should DENY reconstruction when attempt is outside the scheduled time window")
    void testReconstructionFailsWhenOutsideTimeWindow() {
        // Schedule exam for tomorrow
        LocalDateTime futureStart = LocalDateTime.now().plusDays(1);
        LocalDateTime futureEnd = LocalDateTime.now().plusDays(1).plusHours(3);

        Examination exam = examRepository.save(new Examination(
                "Future Exam", "22CSE71", paperEntity,
                futureStart, futureEnd, CENTER_LAT, CENTER_LNG, MAX_RADIUS_METERS
        ));

        // Submit 3 valid shares
        List<SecretShare> shares = paperEntity.getEncryptedPaper().getShares();
        for (int i = 0; i < 3; i++) {
            reconstructionService.submitShare(
                    new SubmitShareRequest(exam.getId(), shares.get(i).getShareIndex(), shares.get(i).getShareValue()),
                    shares.get(i).getAssignedAdminUsername()
            );
        }

        // Execute reconstruction inside geofence but outside time window
        ExecuteReconstructionRequest request = new ExecuteReconstructionRequest(exam.getId(), CENTER_LAT, CENTER_LNG);
        ReconstructionResultResponse result = reconstructionService.executeReconstruction(request, "controller_jane");

        assertFalse(result.isSuccess());
        assertEquals("DENIED", result.getStatus());
        assertFalse(result.isTimeValid(), "Time validation must fail");
        assertTrue(result.getMessage().contains("TIME_WINDOW_VIOLATION"));
        assertNull(result.getDecryptedContent(), "Decrypted content must remain null");
    }

    @Test
    @DisplayName("Should DENY reconstruction when user is outside the authorized geofence region")
    void testReconstructionFailsWhenOutsideGeofence() {
        // Schedule exam active right now
        LocalDateTime now = LocalDateTime.now();
        Examination exam = examRepository.save(new Examination(
                "Active Exam", "22CSE71", paperEntity,
                now.minusMinutes(10), now.plusHours(2), CENTER_LAT, CENTER_LNG, MAX_RADIUS_METERS
        ));

        // Submit 3 valid shares
        List<SecretShare> shares = paperEntity.getEncryptedPaper().getShares();
        for (int i = 0; i < 3; i++) {
            reconstructionService.submitShare(
                    new SubmitShareRequest(exam.getId(), shares.get(i).getShareIndex(), shares.get(i).getShareValue()),
                    shares.get(i).getAssignedAdminUsername()
            );
        }

        // User attempts reconstruction from Chennai (~290 km away: 13.0827, 80.2707)
        double farLat = 13.0827;
        double farLng = 80.2707;

        ExecuteReconstructionRequest request = new ExecuteReconstructionRequest(exam.getId(), farLat, farLng);
        ReconstructionResultResponse result = reconstructionService.executeReconstruction(request, "controller_jane");

        assertFalse(result.isSuccess());
        assertEquals("DENIED", result.getStatus());
        assertTrue(result.isTimeValid(), "Time must be valid");
        assertFalse(result.isGeofenceValid(), "Geofence validation must fail");
        assertTrue(result.getMessage().contains("GEOFENCE_VIOLATION"));
        assertNull(result.getDecryptedContent());
    }

    @Test
    @DisplayName("Should DENY reconstruction when fewer than k shares are submitted")
    void testReconstructionFailsWhenInsufficientSharesSubmitted() {
        LocalDateTime now = LocalDateTime.now();
        Examination exam = examRepository.save(new Examination(
                "Active Exam", "22CSE71", paperEntity,
                now.minusMinutes(10), now.plusHours(2), CENTER_LAT, CENTER_LNG, MAX_RADIUS_METERS
        ));

        // Only submit 2 shares when threshold k = 3
        List<SecretShare> shares = paperEntity.getEncryptedPaper().getShares();
        for (int i = 0; i < 2; i++) {
            reconstructionService.submitShare(
                    new SubmitShareRequest(exam.getId(), shares.get(i).getShareIndex(), shares.get(i).getShareValue()),
                    shares.get(i).getAssignedAdminUsername()
            );
        }

        ExecuteReconstructionRequest request = new ExecuteReconstructionRequest(exam.getId(), CENTER_LAT, CENTER_LNG);
        ReconstructionResultResponse result = reconstructionService.executeReconstruction(request, "controller_jane");

        assertFalse(result.isSuccess());
        assertEquals("DENIED", result.getStatus());
        assertTrue(result.isTimeValid());
        assertTrue(result.isGeofenceValid());
        assertEquals(2, result.getSharesSubmitted());
        assertTrue(result.getMessage().contains("THRESHOLD_VIOLATION"));
        assertNull(result.getDecryptedContent());
    }

    @Test
    @DisplayName("Should ALLOW reconstruction and decrypt question paper when ALL 5 security conditions pass")
    void testReconstructionSuccessWhenAllConditionsSatisfied() {
        LocalDateTime now = LocalDateTime.now();
        Examination exam = examRepository.save(new Examination(
                "Active Exam", "22CSE71", paperEntity,
                now.minusMinutes(10), now.plusHours(2), CENTER_LAT, CENTER_LNG, MAX_RADIUS_METERS
        ));

        // Submit 3 valid shares (Shares #1, #3, #5)
        List<SecretShare> shares = paperEntity.getEncryptedPaper().getShares();
        reconstructionService.submitShare(new SubmitShareRequest(exam.getId(), shares.get(0).getShareIndex(), shares.get(0).getShareValue()), shares.get(0).getAssignedAdminUsername());
        reconstructionService.submitShare(new SubmitShareRequest(exam.getId(), shares.get(2).getShareIndex(), shares.get(2).getShareValue()), shares.get(2).getAssignedAdminUsername());
        reconstructionService.submitShare(new SubmitShareRequest(exam.getId(), shares.get(4).getShareIndex(), shares.get(4).getShareValue()), shares.get(4).getAssignedAdminUsername());

        // User executes reconstruction 50 meters away from center (12.9716, 77.5950)
        double nearLat = 12.9716;
        double nearLng = 77.5950;

        ExecuteReconstructionRequest request = new ExecuteReconstructionRequest(exam.getId(), nearLat, nearLng);
        ReconstructionResultResponse result = reconstructionService.executeReconstruction(request, "controller_jane");

        assertTrue(result.isSuccess(), "Reconstruction must succeed");
        assertEquals("SUCCESS", result.getStatus());
        assertTrue(result.isTimeValid());
        assertTrue(result.isGeofenceValid());
        assertEquals(3, result.getSharesSubmitted());
        assertNotNull(result.getDecryptedContent(), "Decrypted content must not be null");
        assertTrue(result.getDecryptedContent().contains("CONFIDENTIAL FINAL EXAMINATION 2026"), "Decrypted text must match original exam paper");
    }
}
