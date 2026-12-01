# Identity & Organization ERD

This document defines the Entity-Relationship Diagram (ERD) for the **Identity, RBAC, Organization, and Team** tables.

## Agreed Conventions (with T3-M1)

Per [naming-rules.md](./naming-rules.md):
- **Primary Key Type:** `BIGINT AUTO_INCREMENT` (`Long` in Java)
- **Naming:** `snake_case` for all tables and columns
- **Foreign Keys:** `fk_<child_table>_<parent_table>`
- **Unique Constraints:** `uk_<table>_<column>`
- **Indexes:** `idx_<table>_<column>`
- **Flyway Migration Naming:** `V<version>__<description>.sql` (first migration: `V1__create_identity_tables.sql`)

---

## Entity-Relationship Diagram

```mermaid
erDiagram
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
        VARCHAR name UK "NOT NULL (ADMIN, PROJECT_MANAGER, DEVELOPER, VIEWER)"
        VARCHAR description
        TIMESTAMP created_at "NOT NULL"
    }

    permissions {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR name UK "NOT NULL (e.g. PROJECT_CREATE, ISSUE_EDIT)"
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
        VARCHAR name "NOT NULL (unique per organization)"
        VARCHAR description
        TIMESTAMP created_at "NOT NULL"
        TIMESTAMP updated_at "NOT NULL"
    }

    team_members {
        BIGINT team_id PK, FK "-> teams.id"
        BIGINT user_id PK, FK "-> users.id"
        VARCHAR role "NOT NULL, DEFAULT MEMBER"
        TIMESTAMP joined_at "NOT NULL"
    }

    users ||--o{ user_roles : "assigned"
    roles ||--o{ user_roles : "granted to"
    roles ||--o{ role_permissions : "has"
    permissions ||--o{ role_permissions : "assigned to"
    users ||--o{ organizations : "creates"
    organizations ||--o{ teams : "contains"
    teams ||--o{ team_members : "has"
    users ||--o{ team_members : "belongs to"
```

---

## Table Summary

| Table | Purpose | Key Constraints |
|---|---|---|
| `users` | Application user accounts and credentials | `uk_users_email` |
| `roles` | RBAC roles (`ADMIN`, `PROJECT_MANAGER`, `DEVELOPER`, `VIEWER`) | `uk_roles_name` |
| `permissions` | Fine-grained permissions | `uk_permissions_name` |
| `user_roles` | Many-to-many join between `users` and `roles` | `fk_user_roles_users`, `fk_user_roles_roles` |
| `role_permissions` | Many-to-many join between `roles` and `permissions` | `fk_role_permissions_roles`, `fk_role_permissions_permissions` |
| `organizations` | Top-level tenant/organization | `uk_organizations_slug`, `fk_organizations_users` |
| `teams` | Teams within an organization | `uk_teams_org_name`, `fk_teams_organizations` |
| `team_members` | Users belonging to a team | `fk_team_members_teams`, `fk_team_members_users` |

