ALTER TABLE resumes          ADD COLUMN embedding    vector(1536);
ALTER TABLE job_applications ADD COLUMN jd_embedding vector(1536);

CREATE INDEX idx_apps_jd_embedding
  ON job_applications USING hnsw (jd_embedding vector_cosine_ops);