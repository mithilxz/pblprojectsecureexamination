package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.ReconstructionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReconstructionRequestRepository extends JpaRepository<ReconstructionRequest, Long> {

    Optional<ReconstructionRequest> findByExaminationId(Long examinationId);
}
