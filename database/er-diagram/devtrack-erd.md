# DevTrack – Combined System ERD

This document combines the database tables for **Team 1 (Identity & Organization)**, **Team 2 (Projects & Issues)**, and **Team 3 (Sprints, Backlog, Kanban Board, Notifications & Audit Log)** into one shared schema.

## Shared Conventions
Per [naming-rules.md](../../docs/database-design/naming-rules.md):
- **Primary Key Type:** `BIGINT AUTO_INCREMENT` (`Long` in Java) across all teams
- **Naming:** `snake_case` for all tables and columns
- **Foreign Keys:** `fk_<child_table>_<parent_table>`
- **Cross-Team Links:** All cross-team references use `BIGINT` IDs only
- **Shared Table Changes:** Require a Flyway migration PR reviewed and approved by all three team leads

---

## Combined Entity-Relationship Diagram

```mermaid
erDiagram
    %% ===== TEAM 1: Identity, RBAC, Organization & Teams (V1) =====
    users {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR full_name "NOT NULL"
        VARCHAR email UK "NOT NULL"
        VARCHAR password_hash "NOT NULL"
        BOOLEAN active "NOT NULL, DEFAULT TRUE"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    roles {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL"
        VARCHAR description
        TIMESTAMP created_at "NOT NULL"
    }

    permissions {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL"
        VARCHAR description
        TIMESTAMP created_at "NOT NULL"
    }

    user_roles {
        BIGINT user_id PK, FK "-> users.id"
        BIGINT role_id PK, FK "-> roles.id"
    }

    role_permissions {
        BIGINT role_id PK, FK "-> roles.id"
        BIGINT permission_id PK, FK "-> permissions.id"
    }

    organizations {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name "NOT NULL"
        VARCHAR slug UK "NOT NULL"
        VARCHAR description
        BIGINT created_by FK "-> users.id"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    teams {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT organization_id FK "-> organizations.id"
        VARCHAR name "NOT NULL"
        VARCHAR description
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    team_members {
        BIGINT team_id PK, FK "-> teams.id"
        BIGINT user_id PK, FK "-> users.id"
        VARCHAR role "NOT NULL"
        TIMESTAMP joined_at "NOT NULL"
    }

    %% ===== TEAM 2: Projects & Issues (V2) =====
    projects {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT organization_id FK "-> organizations.id"
        VARCHAR project_key UK "NOT NULL"
        VARCHAR name "NOT NULL"
        TEXT description
        BIGINT lead_user_id FK "-> users.id"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    issue_types {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL"
        VARCHAR description
        VARCHAR icon_url
    }

    statuses {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL"
        VARCHAR category "NOT NULL"
        INT sort_order "NOT NULL"
    }

    priorities {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL"
        INT level "NOT NULL"
        VARCHAR color_code
    }

    labels {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT project_id FK "-> projects.id"
        VARCHAR name "NOT NULL"
        VARCHAR color "NOT NULL"
    }

    issues {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT project_id FK "-> projects.id"
        INT issue_number "NOT NULL"
        VARCHAR issue_key UK "NOT NULL"
        VARCHAR title "NOT NULL"
        TEXT description
        BIGINT issue_type_id FK "-> issue_types.id"
        BIGINT status_id FK "-> statuses.id"
        BIGINT priority_id FK "-> priorities.id"
        BIGINT reporter_id FK "-> users.id"
        BIGINT assignee_id FK "-> users.id"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    issue_labels {
        BIGINT issue_id PK, FK "-> issues.id"
        BIGINT label_id PK, FK "-> labels.id"
    }

    comments {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT issue_id FK "-> issues.id"
        BIGINT author_id FK "-> users.id"
        TEXT body "NOT NULL"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    attachments {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT issue_id FK "-> issues.id"
        BIGINT uploaded_by FK "-> users.id"
        VARCHAR file_name "NOT NULL"
        VARCHAR file_url "NOT NULL"
        VARCHAR content_type
        BIGINT file_size "NOT NULL"
        TIMESTAMP created_at "NOT NULL"
    }

    issue_history {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT issue_id FK "-> issues.id"
        BIGINT changed_by FK "-> users.id"
        VARCHAR field_name "NOT NULL"
        TEXT old_value
        TEXT new_value
        TIMESTAMP changed_at "NOT NULL"
    }

    %% ===== TEAM 3: Sprints, Backlog, Board, Notifications & Audit (V3) =====
    sprints {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT project_id FK "-> projects.id"
        VARCHAR name "NOT NULL"
        VARCHAR goal
        VARCHAR status "NOT NULL (PLANNED, ACTIVE, COMPLETED)"
        DATE start_date "NOT NULL"
        DATE end_date "NOT NULL"
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    sprint_issues {
        BIGINT sprint_id PK, FK "-> sprints.id"
        BIGINT issue_id PK, FK "-> issues.id"
        TIMESTAMP added_at "NOT NULL"
    }

    backlog_items {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT project_id FK "-> projects.id"
        BIGINT issue_id UK, FK "-> issues.id"
        INT position "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    boards {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT project_id UK, FK "-> projects.id"
        VARCHAR name "NOT NULL"
        TIMESTAMP created_at "NOT NULL"
    }

    board_columns {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT board_id FK "-> boards.id"
        BIGINT status_id FK "-> statuses.id"
        VARCHAR name "NOT NULL"
        INT sort_order "NOT NULL"
        INT wip_limit
    }

    notifications {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT user_id FK "-> users.id"
        VARCHAR event_type "NOT NULL"
        VARCHAR title "NOT NULL"
        VARCHAR message "NOT NULL"
        VARCHAR target_url
        BOOLEAN is_read "NOT NULL, DEFAULT FALSE"
        TIMESTAMP created_at "NOT NULL"
    }

    notification_preferences {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT user_id FK "-> users.id"
        VARCHAR event_type "NOT NULL"
        BOOLEAN in_app_enabled "NOT NULL, DEFAULT TRUE"
        BOOLEAN email_enabled "NOT NULL, DEFAULT FALSE"
    }

    audit_logs {
        BIGINT id PK "AUTO_INCREMENT"
        BIGINT user_id FK "-> users.id"
        VARCHAR action "NOT NULL"
        VARCHAR entity_type "NOT NULL"
        BIGINT entity_id
        TEXT details
        TIMESTAMP created_at "NOT NULL"
    }

    %% ===== Relationships =====
    users ||--o{ user_roles : "assigned"
    roles ||--o{ user_roles : "granted to"
    roles ||--o{ role_permissions : "has"
    permissions ||--o{ role_permissions : "assigned to"
    users ||--o{ organizations : "creates"
    organizations ||--o{ teams : "contains"
    teams ||--o{ team_members : "has"
    users ||--o{ team_members : "belongs to"

    organizations ||--o{ projects : "owns"
    users ||--o{ projects : "leads"
    projects ||--o{ labels : "defines"
    projects ||--o{ issues : "contains"
    issue_types ||--o{ issues : "classifies"
    statuses ||--o{ issues : "tracks"
    priorities ||--o{ issues : "ranks"
    users ||--o{ issues : "reports"
    users ||--o{ issues : "assigned"
    issues ||--o{ issue_labels : "tagged with"
    labels ||--o{ issue_labels : "applied to"
    issues ||--o{ comments : "has"
    users ||--o{ comments : "authors"
    issues ||--o{ attachments : "has"
    users ||--o{ attachments : "uploads"
    issues ||--o{ issue_history : "audits"
    users ||--o{ issue_history : "changes"

    projects ||--o{ sprints : "plans"
    sprints ||--o{ sprint_issues : "includes"
    issues ||--o{ sprint_issues : "scheduled in"
    projects ||--o{ backlog_items : "orders"
    issues ||--o| backlog_items : "queued as"
    projects ||--o| boards : "has"
    boards ||--o{ board_columns : "contains"
    statuses ||--o{ board_columns : "maps to"
    users ||--o{ notifications : "receives"
    users ||--o{ notification_preferences : "configures"
    users ||--o{ audit_logs : "performs"
```

---

## Cross-Team ID Link Verification

| From (Team) | Foreign Key Column | References (Team) | Type |
|---|---|---|---|
| `projects` (T2) | `organization_id` | `organizations.id` (T1) | `BIGINT` |
| `projects` (T2) | `lead_user_id` | `users.id` (T1) | `BIGINT` |
| `issues` (T2) | `reporter_id`, `assignee_id` | `users.id` (T1) | `BIGINT` |
| `comments` (T2) | `author_id` | `users.id` (T1) | `BIGINT` |
| `attachments` (T2) | `uploaded_by` | `users.id` (T1) | `BIGINT` |
| `issue_history` (T2) | `changed_by` | `users.id` (T1) | `BIGINT` |
| `sprints` (T3) | `project_id` | `projects.id` (T2) | `BIGINT` |
| `sprint_issues` (T3) | `issue_id` | `issues.id` (T2) | `BIGINT` |
| `backlog_items` (T3) | `project_id`, `issue_id` | `projects.id`, `issues.id` (T2) | `BIGINT` |
| `boards` (T3) | `project_id` | `projects.id` (T2) | `BIGINT` |
| `board_columns` (T3) | `status_id` | `statuses.id` (T2) | `BIGINT` |
| `notifications` (T3) | `user_id` | `users.id` (T1) | `BIGINT` |
| `notification_preferences` (T3) | `user_id` | `users.id` (T1) | `BIGINT` |
| `audit_logs` (T3) | `user_id` | `users.id` (T1) | `BIGINT` |