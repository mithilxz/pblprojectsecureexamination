package com.exam.lifecycle.service;

import com.exam.lifecycle.crypto.dto.EncryptedDataResult;
import com.exam.lifecycle.crypto.dto.SecretShareDto;
import com.exam.lifecycle.crypto.exception.CryptoException;
import com.exam.lifecycle.crypto.service.AesCryptoService;
import com.exam.lifecycle.crypto.service.ShamirSecretSharingService;
import com.exam.lifecycle.domain.entity.EncryptedPaper;
import com.exam.lifecycle.domain.entity.QuestionPaper;
import com.exam.lifecycle.domain.entity.SecretShare;
import com.exam.lifecycle.dto.paper.CreatePaperRequest;
import com.exam.lifecycle.dto.paper.QuestionPaperResponse;
import com.exam.lifecycle.dto.paper.SecretShareSummaryDto;
import com.exam.lifecycle.repository.QuestionPaperRepository;
import com.exam.lifecycle.repository.SecretShareRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestionPaperService {

    private final QuestionPaperRepository paperRepository;
    private final SecretShareRepository shareRepository;
    private final AesCryptoService aesCryptoService;
    private final ShamirSecretSharingService shamirService;

    @Autowired
    public QuestionPaperService(QuestionPaperRepository paperRepository,
                                SecretShareRepository shareRepository,
                                AesCryptoService aesCryptoService,
                                ShamirSecretSharingService shamirService) {
        this.paperRepository = paperRepository;
        this.shareRepository = shareRepository;
        this.aesCryptoService = aesCryptoService;
        this.shamirService = shamirService;
    }

    /**
     * Creates and encrypts a new examination paper.
     * Encrypts plaintext via AES-256-GCM, splits the symmetric key using Shamir's (k, n) Secret Sharing,
     * assigns shares to administrators, and securely wipes the raw key from memory.
     */
    @Transactional
    public QuestionPaperResponse createAndEncryptPaper(CreatePaperRequest request, String createdByUsername) {
        byte[] plaintext = request.getContent().getBytes(StandardCharsets.UTF_8);

        // 1. AES-256-GCM Encryption
        EncryptedDataResult encryptionResult = aesCryptoService.encrypt(plaintext);
        byte[] secretKeyBytes = encryptionResult.getSecretKeyBytes();

        try {
            // 2. Shamir's Secret Sharing (k, n) key splitting
            List<SecretShareDto> shareDtos = shamirService.splitSecret(
                    secretKeyBytes,
                    request.getThresholdK(),
                    request.getTotalSharesN()
            );

            // 3. Construct EncryptedPaper
            EncryptedPaper encryptedPaper = new EncryptedPaper(
                    encryptionResult.getCiphertext(),
                    encryptionResult.getIv(),
                    request.getThresholdK(),
                    request.getTotalSharesN()
            );

            List<String> adminUsernames = request.getAssignedAdminUsernames();
            int adminCount = adminUsernames.size();

            // 4. Assign generated shares to administrators
            for (int i = 0; i < shareDtos.size(); i++) {
                SecretShareDto dto = shareDtos.get(i);
                String assignedAdmin = adminUsernames.get(i % adminCount);

                SecretShare share = new SecretShare(
                        dto.getShareIndex(),
                        dto.getShareValue(),
                        assignedAdmin
                );
                encryptedPaper.addShare(share);
            }

            // 5. Save QuestionPaper
            QuestionPaper paper = new QuestionPaper(
                    request.getTitle(),
                    request.getCourseCode(),
                    createdByUsername,
                    encryptedPaper
            );

            QuestionPaper savedPaper = paperRepository.save(paper);
            return mapToResponse(savedPaper);

        } finally {
            // 6. Security Enforcement: Overwrite plaintext secret key bytes in memory
            Arrays.fill(secretKeyBytes, (byte) 0);
        }
    }

    @Transactional(readOnly = true)
    public List<QuestionPaperResponse> getAllPapers() {
        return paperRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public QuestionPaperResponse getPaperById(Long id) {
        QuestionPaper paper = paperRepository.findById(id)
                .orElseThrow(() -> new CryptoException("Question paper not found with ID: " + id));
        return mapToResponse(paper);
    }

    @Transactional(readOnly = true)
    public List<SecretShareSummaryDto> getMyShares(String username) {
        return shareRepository.findByAssignedAdminUsername(username).stream()
                .map(share -> new SecretShareSummaryDto(
                        share.getId(),
                        share.getShareIndex(),
                        share.getAssignedAdminUsername(),
                        share.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    private QuestionPaperResponse mapToResponse(QuestionPaper paper) {
        EncryptedPaper enc = paper.getEncryptedPaper();
        List<SecretShareSummaryDto> shareSummaries = enc.getShares().stream()
                .map(s -> new SecretShareSummaryDto(
                        s.getId(),
                        s.getShareIndex(),
                        s.getAssignedAdminUsername(),
                        s.getCreatedAt()
                ))
                .collect(Collectors.toList());

        return new QuestionPaperResponse(
                paper.getId(),
                paper.getTitle(),
                paper.getCourseCode(),
                paper.getCreatedByUsername(),
                paper.getStatus(),
                paper.getCreatedAt(),
                enc.getThresholdK(),
                enc.getTotalSharesN(),
                shareSummaries
        );
    }
}
