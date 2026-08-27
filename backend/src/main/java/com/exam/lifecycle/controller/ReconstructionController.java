package com.exam.lifecycle.controller;

import com.exam.lifecycle.dto.auth.MessageResponse;
import com.exam.lifecycle.dto.reconstruct.ExecuteReconstructionRequest;
import com.exam.lifecycle.dto.reconstruct.ReconstructionResultResponse;
import com.exam.lifecycle.dto.reconstruct.SubmitShareRequest;
import com.exam.lifecycle.service.ReconstructionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reconstruct")
public class ReconstructionController {

    private final ReconstructionService reconstructionService;

    @Autowired
    public ReconstructionController(ReconstructionService reconstructionService) {
        this.reconstructionService = reconstructionService;
    }

    @PostMapping("/submit-share")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MessageResponse> submitShare(
            @Valid @RequestBody SubmitShareRequest request,
            Authentication authentication) {
        String adminUsername = authentication.getName();
        reconstructionService.submitShare(request, adminUsername);
        return ResponseEntity.ok(new MessageResponse("Share submitted successfully for examination ID: " + request.getExaminationId()));
    }

    @PostMapping("/execute")
    @PreAuthorize("hasRole('EXAM_CONTROLLER') or hasRole('ADMIN')")
    public ResponseEntity<ReconstructionResultResponse> executeReconstruction(
            @Valid @RequestBody ExecuteReconstructionRequest request,
            Authentication authentication) {
        String controllerUsername = authentication.getName();
        ReconstructionResultResponse response = reconstructionService.executeReconstruction(request, controllerUsername);
        return ResponseEntity.ok(response);
    }
}
