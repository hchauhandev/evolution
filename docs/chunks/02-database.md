# Chunk 2 - Database and migrations

22 to 26 Dec 2026.

## What was built

- PostgreSQL 18 in Docker for local work, through the developer's `compose.yaml`.
- A Flyway migration that creates `app_user` and `plan`. The [diagram](../diagrams/database.md) shows them.
- Classes that save and load a plan, with tests against a throwaway PostgreSQL 18.
- A `local` profile that adds one sample plan to an empty database.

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

## Result

The verifier needed three rounds.
Round 1 asked for proof that a second start changes nothing, so a test now starts the app twice on one database.
Round 2 failed on Windows line endings in one local file; the committed file was correct.
Round 3 passed all 5 checks it could judge, and the developer confirmed the sixth, seeing the sample plan in the local database.

## Not done or not checked

- No kept test shows the app refusing to start when a table and its class differ. It was seen once, on a throwaway copy.
- No use case or web address saves a plan yet. Nothing can be written from outside until sign-in exists.
- A person who still has plans cannot be deleted. Deleting an account will need a decision.
- The local database password is in the repository on purpose. A deployed app must get its own through `DATABASE_PASSWORD`.
