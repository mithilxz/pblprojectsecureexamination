package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.Examination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExaminationRepository extends JpaRepository<Examination, Long> {

    List<Examination> findByCourseCode(String courseCode);
}
