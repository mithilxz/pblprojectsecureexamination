package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.EncryptedPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EncryptedPaperRepository extends JpaRepository<EncryptedPaper, Long> {
}
