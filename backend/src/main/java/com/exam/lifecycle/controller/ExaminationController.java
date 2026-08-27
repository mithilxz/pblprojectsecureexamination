package com.exam.lifecycle.controller;

import com.exam.lifecycle.dto.exam.CreateExamRequest;
import com.exam.lifecycle.dto.exam.ExaminationResponse;
import com.exam.lifecycle.service.ExaminationScheduleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/exams")
public class ExaminationController {

    private final ExaminationScheduleService examService;

    @Autowired
    public ExaminationController(ExaminationScheduleService examService) {
        this.examService = examService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('EXAM_CONTROLLER')")
    public ResponseEntity<ExaminationResponse> scheduleExamination(@Valid @RequestBody CreateExamRequest request) {
        return ResponseEntity.ok(examService.scheduleExamination(request));
    }

    @GetMapping
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN') or hasRole('EXAM_CONTROLLER')")
    public ResponseEntity<List<ExaminationResponse>> getAllExaminations() {
        return ResponseEntity.ok(examService.getAllExaminations());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY') or hasRole('ADMIN') or hasRole('EXAM_CONTROLLER')")
    public ResponseEntity<ExaminationResponse> getExaminationById(@PathVariable Long id) {
        return ResponseEntity.ok(examService.getExaminationById(id));
    }
}
