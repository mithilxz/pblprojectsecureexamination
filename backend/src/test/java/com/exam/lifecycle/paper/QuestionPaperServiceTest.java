package com.exam.lifecycle.paper;

import com.exam.lifecycle.domain.entity.EncryptedPaper;
import com.exam.lifecycle.domain.entity.QuestionPaper;
import com.exam.lifecycle.domain.entity.SecretShare;

import com.exam.lifecycle.dto.paper.CreatePaperRequest;
import com.exam.lifecycle.dto.paper.QuestionPaperResponse;
import com.exam.lifecycle.repository.EncryptedPaperRepository;
import com.exam.lifecycle.repository.QuestionPaperRepository;
import com.exam.lifecycle.repository.SecretShareRepository;
import com.exam.lifecycle.service.QuestionPaperService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class QuestionPaperServiceTest {

    @Autowired
    private QuestionPaperService paperService;

    @Autowired
    private QuestionPaperRepository paperRepository;

    @Autowired
    private EncryptedPaperRepository encryptedPaperRepository;

    @Autowired
    private SecretShareRepository shareRepository;

    @BeforeEach
    void setUp() {
        paperRepository.deleteAll();
    }

    @Test
    @DisplayName("Should successfully create paper, encrypt with AES-256-GCM, generate (3,5) SSS shares, and assign to admins")
    void testCreateAndEncryptPaperSuccess() {
        String paperContent = "CONFIDENTIAL FINAL EXAMINATION 2026\nCourse: Cryptography 22CSE71\nQ1: Formulate Shamir Secret Sharing.";

        CreatePaperRequest request = new CreatePaperRequest(
                "Cryptography Midterm 2026",
                "22CSE71",
                paperContent,
                3, // k = 3
                5, // n = 5
                List.of("admin_alice", "admin_bob", "admin_charlie")
        );

        QuestionPaperResponse response = paperService.createAndEncryptPaper(request, "prof_smith");

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Cryptography Midterm 2026", response.getTitle());
        assertEquals("22CSE71", response.getCourseCode());
        assertEquals("prof_smith", response.getCreatedByUsername());
        assertEquals(3, response.getThresholdK());
        assertEquals(5, response.getTotalSharesN());
        assertEquals(5, response.getShares().size());

        // Verify database persistence
        QuestionPaper paper = paperRepository.findById(response.getId()).orElseThrow();
        EncryptedPaper encPaper = paper.getEncryptedPaper();

        assertNotNull(encPaper.getCiphertext());
        assertNotNull(encPaper.getIv());
        assertEquals(12, encPaper.getIv().length, "GCM IV must be 12 bytes");
        assertFalse(new String(encPaper.getCiphertext()).contains("CONFIDENTIAL"), "Ciphertext must not leak plaintext");

        // Verify secret share distribution
        List<SecretShare> savedShares = encPaper.getShares();
        assertEquals(5, savedShares.size());
        assertEquals("admin_alice", savedShares.get(0).getAssignedAdminUsername());
        assertEquals("admin_bob", savedShares.get(1).getAssignedAdminUsername());
        assertEquals("admin_charlie", savedShares.get(2).getAssignedAdminUsername());
        assertEquals("admin_alice", savedShares.get(3).getAssignedAdminUsername()); // Wrapped assignment
    }
}
