package com.exam.lifecycle.service;

import com.exam.lifecycle.domain.entity.Examination;
import com.exam.lifecycle.domain.entity.QuestionPaper;
import com.exam.lifecycle.dto.exam.CreateExamRequest;
import com.exam.lifecycle.dto.exam.ExaminationResponse;
import com.exam.lifecycle.repository.ExaminationRepository;
import com.exam.lifecycle.repository.QuestionPaperRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExaminationScheduleService {

    private final ExaminationRepository examRepository;
    private final QuestionPaperRepository paperRepository;

    @Autowired
    public ExaminationScheduleService(ExaminationRepository examRepository,
                                       QuestionPaperRepository paperRepository) {
        this.examRepository = examRepository;
        this.paperRepository = paperRepository;
    }

    @Transactional
    public ExaminationResponse scheduleExamination(CreateExamRequest request) {
        QuestionPaper paper = paperRepository.findById(request.getQuestionPaperId())
                .orElseThrow(() -> new IllegalArgumentException("Question paper not found with ID: " + request.getQuestionPaperId()));

        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        Examination exam = new Examination(
                request.getTitle(),
                request.getCourseCode(),
                paper,
                request.getStartTime(),
                request.getEndTime(),
                request.getCenterLatitude(),
                request.getCenterLongitude(),
                request.getAllowedRadiusMeters()
        );

        Examination savedExam = examRepository.save(exam);
        return mapToResponse(savedExam);
    }

    @Transactional(readOnly = true)
    public List<ExaminationResponse> getAllExaminations() {
        return examRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ExaminationResponse getExaminationById(Long id) {
        Examination exam = examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Examination not found with ID: " + id));
        return mapToResponse(exam);
    }

    /**
     * Backend-enforced time window verification using server clock.
     */
    public boolean isTimeWindowValid(Examination exam, LocalDateTime now) {
        return !now.isBefore(exam.getStartTime()) && !now.isAfter(exam.getEndTime());
    }

    private ExaminationResponse mapToResponse(Examination exam) {
        return new ExaminationResponse(
                exam.getId(),
                exam.getTitle(),
                exam.getCourseCode(),
                exam.getQuestionPaper().getId(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getCenterLatitude(),
                exam.getCenterLongitude(),
                exam.getAllowedRadiusMeters(),
                exam.getStatus(),
                exam.getCreatedAt(),
                exam.getQuestionPaper().getEncryptedPaper().getThresholdK(),
                exam.getQuestionPaper().getEncryptedPaper().getTotalSharesN()
        );
    }
}
