# Chunk 1 - First API slice and the quality guards

Started 22 Dec 2026.

## The plan

One endpoint, built the way every later one will be: `GET /api/days-to-go?minutesLeft=540&minutesPerDay=45` returns `{"daysToGo": 12}`.
It is the gentle "to go" number that chunk 7 describes, and it needs no database.

- The AI writes the application code, the guards and the pipeline.
- The developer breaks the guards on purpose, locally and on GitHub. The split was reversed partway through this chunk (L26 in the plan).

## Done when

1. `./mvnw verify` passes, and runs the format check, the tests with a coverage report, the architecture test and the bug check.
2. The example above returns 12, and part of a day counts as a whole day.
3. No minutes left returns 0. That is a finished plan, not an error.
4. A missing or non-numeric value, a negative `minutesLeft`, or a `minutesPerDay` below 1 returns status 400 as `application/problem+json`.
5. An unexpected failure returns status 500 in the same format and shows no internal detail.
6. `domain` cannot depend on Spring, on database code, or on the other layers.
7. The pipeline runs on every push and is green on GitHub.
8. `main` refuses a change whose pipeline has not passed, for administrators too.
9. The developer broke a rule on purpose and saw the right guard fail.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Changes reach `main` only through a pull request with a green pipeline | A pipeline alone only marks a bad push red; it does not stop it | Every change needs a branch and a short wait |
| No format-after-edit hook | It would start Maven after every edit, and the full check catches anything missed | Formatting is a command to run before each commit |
| Palantir code style, through Spotless | It runs on Java 17; the newest google-java-format needs Java 21 | None |
| Spring's validation starter | Input rules sit on the controller's parameters, not in its code | One more dependency |
