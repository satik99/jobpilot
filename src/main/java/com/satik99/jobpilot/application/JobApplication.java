package com.satik99.jobpilot.application;

import com.satik99.jobpilot.application.ApplicationDtos.ApplicationRequest;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false) private String company;
    @Column(name = "role_title", nullable = false) private String roleTitle;
    private String location;
    @Column(name = "job_url") private String jobUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(name = "salary_min") private Integer salaryMin;
    @Column(name = "salary_max") private Integer salaryMax;
    @Column(name = "job_description", columnDefinition = "text") private String jobDescription;
    @Column(columnDefinition = "text") private String notes;
    @Column(name = "applied_on") private LocalDate appliedOn;
    @Column(name = "follow_up_on") private LocalDate followUpOn;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    protected JobApplication() {}

    public JobApplication(Long userId) {
        this.userId = userId;
    }

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void updateDetails(ApplicationRequest r) {
        company = r.company().trim();
        roleTitle = r.roleTitle().trim();
        location = r.location();
        jobUrl = r.jobUrl();
        salaryMin = r.salaryMin();
        salaryMax = r.salaryMax();
        jobDescription = r.jobDescription();
        notes = r.notes();
        appliedOn = r.appliedOn();
        followUpOn = r.followUpOn();
    }

    public void changeStatus(ApplicationStatus next) {
        status = next;
        if (next == ApplicationStatus.APPLIED && appliedOn == null) {
            appliedOn = LocalDate.now();
        }
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getCompany() { return company; }
    public String getRoleTitle() { return roleTitle; }
    public String getLocation() { return location; }
    public String getJobUrl() { return jobUrl; }
    public ApplicationStatus getStatus() { return status; }
    public Integer getSalaryMin() { return salaryMin; }
    public Integer getSalaryMax() { return salaryMax; }
    public String getJobDescription() { return jobDescription; }
    public String getNotes() { return notes; }
    public LocalDate getAppliedOn() { return appliedOn; }
    public LocalDate getFollowUpOn() { return followUpOn; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}