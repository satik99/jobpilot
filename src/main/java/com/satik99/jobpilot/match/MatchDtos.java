package com.satik99.jobpilot.match;

import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public final class MatchDtos {
    private MatchDtos() {}

    public record MatchRequest(@NotNull Long resumeId) {}

    public record MatchReportDto(Long id, Long applicationId, Long resumeId,
                                 int overallScore, int skillScore, Integer semanticScore,
                                 List<String> matchedSkills, List<String> missingRequired,
                                 List<String> missingOptional, String summary,
                                 List<String> suggestions, Instant createdAt) {
        public static MatchReportDto from(MatchReport r) {
            return new MatchReportDto(r.getId(), r.getApplicationId(), r.getResumeId(),
                    r.getOverallScore(), r.getSkillScore(), r.getSemanticScore(),
                    r.getMatchedSkills(), r.getMissingRequired(), r.getMissingOptional(),
                    r.getSummary(), r.getSuggestions(), r.getCreatedAt());
        }
    }
}