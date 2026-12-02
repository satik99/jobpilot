package com.satik99.jobpilot.match;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchReportRepository extends JpaRepository<MatchReport, Long> {
    List<MatchReport> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}