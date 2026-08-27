package com.exam.lifecycle.repository;

import com.exam.lifecycle.domain.entity.SecretShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecretShareRepository extends JpaRepository<SecretShare, Long> {

    List<SecretShare> findByAssignedAdminUsername(String assignedAdminUsername);
}
