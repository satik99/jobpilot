package com.satik99.jobpilot.match;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "match_reports")
public class MatchReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false) private Long applicationId;
    @Column(name = "resume_id", nullable = false) private Long resumeId;
    @Column(name = "overall_score", nullable = false) private int overallScore;
    @Column(name = "skill_score", nullable = false) private int skillScore;
    @Column(name = "semantic_score") private Integer semanticScore;

    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "matched_skills", nullable = false)
    private List<String> matchedSkills;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "missing_required", nullable = false)
    private List<String> missingRequired;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "missing_optional", nullable = false)
    private List<String> missingOptional;

    @Column(nullable = false, columnDefinition = "text") private String summary;

    @JdbcTypeCode(SqlTypes.JSON) @Column(nullable = false)
    private List<String> suggestions;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected MatchReport() {}

    public MatchReport(Long applicationId, Long resumeId, int overallScore, int skillScore, Integer semanticScore,
                       List<String> matchedSkills, List<String> missingRequired, List<String> missingOptional,
                       String summary, List<String> suggestions) {
        this.applicationId = applicationId;
        this.resumeId = resumeId;
        this.overallScore = overallScore;
        this.skillScore = skillScore;
        this.semanticScore = semanticScore;
        this.matchedSkills = matchedSkills;
        this.missingRequired = missingRequired;
        this.missingOptional = missingOptional;
        this.summary = summary;
        this.suggestions = suggestions;
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public Long getResumeId() { return resumeId; }
    public int getOverallScore() { return overallScore; }
    public int getSkillScore() { return skillScore; }
    public Integer getSemanticScore() { return semanticScore; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public List<String> getMissingRequired() { return missingRequired; }
    public List<String> getMissingOptional() { return missingOptional; }
    public String getSummary() { return summary; }
    public List<String> getSuggestions() { return suggestions; }
    public Instant getCreatedAt() { return createdAt; }
}