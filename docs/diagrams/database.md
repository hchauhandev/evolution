# Database

The tables as the migrations in `src/main/resources/db/migration` create them.
GitHub draws the diagram below.

```mermaid
erDiagram
    app_user ||--o{ plan : owns
    spring_session ||--o{ spring_session_attributes : holds
    app_user {
        uuid id PK
        text google_subject UK "Google's permanent id"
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

Every column of `app_user` and `plan` is required.
A person can have no plans or many, and a plan always has exactly one owner.
A person who still has plans cannot be deleted.

The two session tables belong to Spring Session, which decides their columns.
A session names a person by id, but the tables are not linked, because a session also exists before anybody has signed in.

Flyway also keeps a table of its own, `flyway_schema_history`, which records the migrations that have run.
