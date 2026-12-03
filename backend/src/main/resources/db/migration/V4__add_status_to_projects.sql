ALTER TABLE projects
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' AFTER description;

CREATE INDEX idx_projects_status ON projects (status);