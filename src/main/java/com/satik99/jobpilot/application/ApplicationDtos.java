package com.satik99.jobpilot.application;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;

public final class ApplicationDtos {
    private ApplicationDtos() {}

    public record ApplicationRequest(
            @NotBlank @Size(max = 120) String company,
            @NotBlank @Size(max = 160) String roleTitle,
            @Size(max = 120) String location,
            @Size(max = 500)
            @Pattern(regexp = "^https?://.*", message = "must start with http:// or https://")
            String jobUrl,
            ApplicationStatus status,          // only used on create
            @PositiveOrZero Integer salaryMin,
            @PositiveOrZero Integer salaryMax,
            @Size(max = 20000) String jobDescription,
            @Size(max = 5000) String notes,
            LocalDate appliedOn,
            LocalDate followUpOn) {

        @AssertTrue(message = "salaryMin must not exceed salaryMax")
        public boolean isSalaryRangeValid() {
            return salaryMin == null || salaryMax == null || salaryMin <= salaryMax;
        }
    }

    public record StatusRequest(@NotNull ApplicationStatus status) {}

    public record ApplicationDto(
            Long id, String company, String roleTitle, String location, String jobUrl,
            ApplicationStatus status, Integer salaryMin, Integer salaryMax,
            String jobDescription, String notes, LocalDate appliedOn, LocalDate followUpOn,
            long version, Instant createdAt, Instant updatedAt) {

        public static ApplicationDto from(JobApplication a) {
            return new ApplicationDto(a.getId(), a.getCompany(), a.getRoleTitle(), a.getLocation(),
                    a.getJobUrl(), a.getStatus(), a.getSalaryMin(), a.getSalaryMax(),
                    a.getJobDescription(), a.getNotes(), a.getAppliedOn(), a.getFollowUpOn(),
                    a.getVersion(), a.getCreatedAt(), a.getUpdatedAt());
        }
    }

    public record StatusChangeDto(ApplicationStatus fromStatus, ApplicationStatus toStatus, Instant changedAt) {
        public static StatusChangeDto from(StatusChange c) {
            return new StatusChangeDto(c.getFromStatus(), c.getToStatus(), c.getChangedAt());
        }
    }
}