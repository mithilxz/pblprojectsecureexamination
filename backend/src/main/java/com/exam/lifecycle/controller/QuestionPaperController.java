package com.exam.lifecycle.controller;

import com.exam.lifecycle.dto.paper.CreatePaperRequest;
import com.exam.lifecycle.dto.paper.QuestionPaperResponse;
import com.exam.lifecycle.dto.paper.SecretShareSummaryDto;
import com.exam.lifecycle.service.QuestionPaperService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/papers")
public class QuestionPaperController {

    private final QuestionPaperService paperService;

    @Autowired
    public QuestionPaperController(QuestionPaperService paperService) {
        this.paperService = paperService;
    }

    @PostMapping("/upload")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN')")
    public ResponseEntity<QuestionPaperResponse> uploadAndEncryptPaper(
            @Valid @RequestBody CreatePaperRequest request,
            Authentication authentication) {
        String createdByUsername = authentication.getName();
        QuestionPaperResponse response = paperService.createAndEncryptPaper(request, createdByUsername);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN') or hasRole('EXAM_CONTROLLER')")
    public ResponseEntity<List<QuestionPaperResponse>> getAllPapers() {
        return ResponseEntity.ok(paperService.getAllPapers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN') or hasRole('EXAM_CONTROLLER')")
    public ResponseEntity<QuestionPaperResponse> getPaperById(@PathVariable Long id) {
        return ResponseEntity.ok(paperService.getPaperById(id));
    }

    @GetMapping("/my-shares")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SecretShareSummaryDto>> getMyAssignedShares(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(paperService.getMyShares(username));
    }
}
