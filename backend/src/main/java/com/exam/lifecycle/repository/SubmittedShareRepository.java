package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.SubmittedShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubmittedShareRepository extends JpaRepository<SubmittedShare, Long> {
}
