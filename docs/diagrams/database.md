# Database

The tables as the migrations in `src/main/resources/db/migration` create them.
GitHub draws the diagram below.

```mermaid
erDiagram
    app_user ||--o{ plan : owns
    app_user {
        uuid id PK
        timestamptz created_at
    }
    plan {
        uuid id PK
        uuid owner_id FK "indexed"
        text title
        text theme
        integer highest_stage "at least 1"
        timestamptz created_at
    }
```

Every column is required.
A person can have no plans or many, and a plan always has exactly one owner.
A person who still has plans cannot be deleted.

Flyway also keeps a table of its own, `flyway_schema_history`, which records the migrations that have run.
