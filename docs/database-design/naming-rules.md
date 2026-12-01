# Database Naming & Migration Rules

## 1. Naming Conventions
- **Tables & Columns:** Always use `snake_case` (e.g., `users`, `issues`, `project_id`, `created_at`).
- **Primary Keys:** Use `id` (`BIGINT AUTO_INCREMENT`, `Long` in Java) across all teams.
- **Foreign Keys:** Use `fk_<child_table>_<parent_table>` (e.g., `fk_issue_project`).
- **Unique Constraints & Indexes:** Use `uk_<table>_<column>` and `idx_<table>_<column>`.

## 2. Migration Tool & File Naming (Flyway)
- **Tool:** Flyway (`flyway-core` and `flyway-mysql` configured in `backend/pom.xml`).
- **Location:** `backend/src/main/resources/db/migration/`
- **File Naming:** `V<version>__<description>.sql` (with a **double underscore** `__`), e.g., `V1__init_schema.sql`.
- **Rules:**
  - Never modify an already-applied migration file; create a new versioned file instead.
  - All migrations must run cleanly on an empty database.
  - Shared tables change only through a PR reviewed and approved by all three leads.

## 3. One-Command Database Startup

### Option A: Docker Compose
From the repository root, run:
```bash
docker compose up -d
```

### Option B: Local MySQL 8.0 (without Docker)
With MySQL Server 8.0 running on `localhost:3306` (`root` / `root`), create the database in one command:
```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS devtrack_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```
