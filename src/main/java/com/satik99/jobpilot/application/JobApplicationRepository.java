package com.satik99.jobpilot.application;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    @Query("""
            select a from JobApplication a
            where a.userId = :userId
              and (:status is null or a.status = :status)
              and (lower(a.company) like :pattern or lower(a.roleTitle) like :pattern)
            order by a.updatedAt desc
            """)
    List<JobApplication> search(@Param("userId") Long userId,
                                @Param("status") ApplicationStatus status,
                                @Param("pattern") String pattern);
}