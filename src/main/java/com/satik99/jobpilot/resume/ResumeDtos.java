package com.satik99.jobpilot.resume;

import java.time.Instant;

public final class ResumeDtos {
    private ResumeDtos() {}

    /** For lists: no full text, keeps responses small. */
    public record ResumeSummary(Long id, String title, String fileName, int characters, Instant createdAt) {
        public static ResumeSummary from(Resume r) {
            return new ResumeSummary(r.getId(), r.getTitle(), r.getFileName(),
                    r.getContent().length(), r.getCreatedAt());
        }
    }

    public record ResumeDetail(Long id, String title, String fileName, String content, Instant createdAt) {
        public static ResumeDetail from(Resume r) {
            return new ResumeDetail(r.getId(), r.getTitle(), r.getFileName(), r.getContent(), r.getCreatedAt());
        }
    }
}