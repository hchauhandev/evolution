# Chunk 2 - Database and migrations

Started 22 Dec 2026.

## The plan

PostgreSQL in Docker, two tables created by a migration, and a plan saved and read back.

- The developer writes `compose.yaml`.
- The AI writes the database part of `pom.xml`, the settings and the first migration, the Java classes that save and load a plan, their tests, a sample row for local use, and the decision page on PostgreSQL.

## Done when

1. `./mvnw verify` passes here and on GitHub, and its database tests run against a real PostgreSQL 18 in a throwaway container.
2. Starting from an empty database, the app creates its own tables through the migration. Starting it again changes nothing.
3. Hibernate never creates or changes a table; it only checks that the tables match the classes.
4. A saved plan reads back with the same values.
5. The database itself refuses a plan that has no owner.
6. The developer saw the sample row in the local database.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Only `app_user` and `plan` now; each other table comes with the chunk that first uses it | A later table is one more migration, and unused tables would be guesses | The full design is not seen up front |
| PostgreSQL 18, not 19 | It is the default at Neon, the production host, which still lists limits for 19. Checked 22 Dec 2026. | None |
| Tests use a real PostgreSQL in a container | A fake database hides mistakes the real one catches | Docker must be running for `./mvnw verify` |
| The app always runs in UTC | PostgreSQL refused the old zone name that Java reports on the developer's machine, and dates must not depend on a computer's setting | "Today" for a user must later come from the user's own zone |
| The sample row is written only under the `local` profile | A deployed app must never get a made-up user | One more word when starting the app |
| The local database uses port 5433 | Another PostgreSQL already uses 5432 on the developer's machine | None |

Why PostgreSQL and Flyway: [decision 0002](../decisions/0002-postgresql-and-migrations.md).
