package com.satik99.jobpilot.ai;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** All pgvector reads/writes. JPA doesn't know the vector columns, so we use plain SQL. */
@Repository
public class EmbeddingStore {

    public record PendingJob(Long id, String jobDescription) {}
    public record BestMatch(Long applicationId, String company, String roleTitle, String status, int similarity) {}

    private final JdbcTemplate jdbc;

    public EmbeddingStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean resumeHasEmbedding(Long resumeId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "select embedding is not null from resumes where id = ?", Boolean.class, resumeId));
    }

    public void saveResumeEmbedding(Long resumeId, float[] vector) {
        jdbc.update("update resumes set embedding = ?::vector where id = ?", toLiteral(vector), resumeId);
    }

    public boolean jobHasEmbedding(Long applicationId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "select jd_embedding is not null from job_applications where id = ?", Boolean.class, applicationId));
    }

    public void saveJobEmbedding(Long applicationId, float[] vector) {
        jdbc.update("update job_applications set jd_embedding = ?::vector where id = ?", toLiteral(vector), applicationId);
    }

    /** Called when a job description is edited: the old vector no longer matches the text. */
    public void clearJobEmbedding(Long applicationId) {
        jdbc.update("update job_applications set jd_embedding = null where id = ?", applicationId);
    }

    /** Cosine similarity (1 = same meaning). <=> is pgvector's cosine-distance operator. */
    public double similarity(Long applicationId, Long resumeId) {
        Double value = jdbc.queryForObject("""
                select 1 - (a.jd_embedding <=> r.embedding)
                from job_applications a, resumes r
                where a.id = ? and r.id = ?
                """, Double.class, applicationId, resumeId);
        return value == null ? 0 : value;
    }

    public List<PendingJob> jobsMissingEmbedding(Long userId, int limit) {
        return jdbc.query("""
                select id, job_description from job_applications
                where user_id = ? and jd_embedding is null and coalesce(job_description, '') <> ''
                limit ?
                """, (rs, i) -> new PendingJob(rs.getLong("id"), rs.getString("job_description")), userId, limit);
    }

    /** Rank this user's jobs by similarity to one resume, best first. */
    public List<BestMatch> rank(Long userId, Long resumeId, int limit) {
        return jdbc.query("""
                select a.id, a.company, a.role_title, a.status,
                       round((1 - (a.jd_embedding <=> r.embedding)) * 100)::int as similarity
                from job_applications a
                join resumes r on r.id = ? and r.user_id = a.user_id
                where a.user_id = ? and a.jd_embedding is not null and r.embedding is not null
                order by a.jd_embedding <=> r.embedding
                limit ?
                """, (rs, i) -> new BestMatch(rs.getLong("id"), rs.getString("company"),
                        rs.getString("role_title"), rs.getString("status"), rs.getInt("similarity")),
                resumeId, userId, limit);
    }

    static String toLiteral(float[] v) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i]);
        }
        return sb.append(']').toString();
    }
}