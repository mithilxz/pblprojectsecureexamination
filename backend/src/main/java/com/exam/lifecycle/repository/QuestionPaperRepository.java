package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.QuestionPaper;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionPaperRepository extends JpaRepository<QuestionPaper, Long> {

    List<QuestionPaper> findByCreatedByUsername(String createdByUsername);

    List<QuestionPaper> findByCourseCode(String courseCode);
}
