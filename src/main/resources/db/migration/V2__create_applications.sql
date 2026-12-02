CREATE TABLE job_applications (
  id              BIGSERIAL PRIMARY KEY,
  user_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  company         VARCHAR(120) NOT NULL,
  role_title      VARCHAR(160) NOT NULL,
  location        VARCHAR(120),
  job_url         VARCHAR(500),
  status          VARCHAR(20)  NOT NULL,
  salary_min      INTEGER,
  salary_max      INTEGER,
  job_description TEXT,
  notes           TEXT,
  applied_on      DATE,
  follow_up_on    DATE,
  version         BIGINT       NOT NULL DEFAULT 0,
  created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_apps_user_status ON job_applications(user_id, status);

CREATE TABLE status_changes (
  id             BIGSERIAL PRIMARY KEY,
  application_id BIGINT      NOT NULL REFERENCES job_applications(id) ON DELETE CASCADE,
  from_status    VARCHAR(20),
  to_status      VARCHAR(20) NOT NULL,
  changed_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_status_changes_app ON status_changes(application_id);