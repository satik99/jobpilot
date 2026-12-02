CREATE TABLE match_reports (
  id               BIGSERIAL PRIMARY KEY,
  application_id   BIGINT      NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,
  resume_id        BIGINT      NOT NULL REFERENCES resumes(id) ON DELETE CASCADE,
  overall_score    INTEGER     NOT NULL,
  skill_score      INTEGER     NOT NULL,
  semantic_score   INTEGER,                -- filled in Phase 5B
  matched_skills   JSONB       NOT NULL,
  missing_required JSONB       NOT NULL,
  missing_optional JSONB       NOT NULL,
  summary          TEXT        NOT NULL,
  suggestions      JSONB       NOT NULL,
  created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_match_reports_app ON match_reports(application_id, created_at DESC);