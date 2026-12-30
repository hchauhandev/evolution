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
    model_call {
        uuid id PK
        text model
        text prompt_version
        text outcome "STARTED until the model answers"
        bigint duration_ms "may be empty"
        integer input_tokens "may be empty"
        integer output_tokens "may be empty"
        text request_id "may be empty"
        timestamptz created_at "indexed"
    }
```

Every column of `app_user` and `plan` is required.
A person can have no plans or many, and a plan always has exactly one owner.
A person who still has plans cannot be deleted.

Every question to a language model leaves one row in `model_call`, written before the question is sent.
It is not linked to a person, and it never holds the question or the answer.
The daily limit counts its rows of the last 24 hours.

The two session tables belong to Spring Session, which decides their columns.
A session names a person by id, but the tables are not linked, because a session also exists before anybody has signed in.

Flyway also keeps a table of its own, `flyway_schema_history`, which records the migrations that have run.
