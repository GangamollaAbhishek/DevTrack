# Project & Issue Domain ERD

## Issue Key Format
Every issue is uniquely identified by a human-readable key formatted as **`<PROJECT_KEY>-<ISSUE_NUMBER>`** (for example, `DEV-1`, `DEV-2`):
- `projects.project_key`: Uppercase project prefix (`VARCHAR(16)`, unique across the system, e.g., `DEV`).
- `issues.issue_number`: Sequential positive integer scoped per project (`UNIQUE(project_id, issue_number)`).
- `issues.issue_key`: Combined unique identifier (`VARCHAR(32)`, `UNIQUE`) derived as `<PROJECT_KEY>-<ISSUE_NUMBER>`.

## Entity-Relationship Diagram

```mermaid
erDiagram
    ORGANIZATIONS ||--o{ PROJECTS : "owns"
    USERS ||--o{ PROJECTS : "leads (lead_user_id)"
    PROJECTS ||--o{ LABELS : "defines"
    PROJECTS ||--o{ ISSUES : "contains"
    ISSUE_TYPES ||--o{ ISSUES : "classifies"
    STATUSES ||--o{ ISSUES : "tracks"
    PRIORITIES ||--o{ ISSUES : "ranks"
    USERS ||--o{ ISSUES : "reports (reporter_id)"
    USERS ||--o{ ISSUES : "assigned (assignee_id)"
    ISSUES ||--o{D ISSUE_LABELS : "tagged with"
    LABELS ||--o{ ISSUE_LABELS : "applied to"
    ISSUES ||--o{ COMMENTS : "has"
    USERS ||--o{ COMMENTS : "authors"
    ISSUES ||--o{ ATTACHMENTS : "has"
    USERS ||--o{ ATTACHMENTS : "uploads"
    ISSUES ||--o{ ISSUE_HISTORY : "audits"
    USERS ||--o{ ISSUE_HISTORY : "changes"

    PROJECTS {
        bigint id PK
        bigint organization_id FK
        varchar project_key UK
        varchar name
        text description
        bigint lead_user_id FK
        timestamp created_at
        timestamp updated_at
    }

    ISSUE_TYPES {
        bigint id PK
        varchar name UK
        varchar description
        varchar icon_url
    }

    STATUSES {
        bigint id PK
        varchar name UK
        varchar category
        int sort_order
    }

    PRIORITIES {
        bigint id PK
        varchar name UK
        int level
        varchar color_code
    }

    LABELS {
        bigint id PK
        bigint project_id FK
        varchar name
        varchar color
    }

    ISSUES {
        bigint id PK
        bigint project_id FK
        int issue_number
        varchar issue_key UK
        varchar title
        text description
        bigint issue_type_id FK
        bigint status_id FK
        bigint priority_id FK
        bigint reporter_id FK
        bigint assignee_id FK
        timestamp created_at
        timestamp updated_at
    }

    ISSUE_LABELS {
        bigint issue_id PK,FK
        bigint label_id PK,FK
    }

    COMMENTS {
        bigint id PK
        bigint issue_id FK
        bigint author_id FK
        text body
        timestamp created_at
        timestamp updated_at
    }

    ATTACHMENTS {
        bigint id PK
        bigint issue_id FK
        bigint uploaded_by FK
        varchar file_name
        varchar file_url
        varchar content_type
        bigint file_size
        timestamp created_at
    }

    ISSUE_HISTORY {
        bigint id PK
        bigint issue_id FK
        bigint changed_by FK
        varchar field_name
        text old_value
        text new_value
        timestamp changed_at
    }
