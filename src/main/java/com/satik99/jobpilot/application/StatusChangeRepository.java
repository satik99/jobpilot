package com.satik99.jobpilot.application;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusChangeRepository extends JpaRepository<StatusChange, Long> {
    List<StatusChange> findByApplicationIdOrderByChangedAtAsc(Long applicationId);
}