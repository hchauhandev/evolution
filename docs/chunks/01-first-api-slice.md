# Chunk 1 - First API slice and the quality guards

22 Dec 2026.

## What was built

- `GET /api/days-to-go?minutesLeft=540&minutesPerDay=45` returns `{"daysToGo":12}`. Part of a day counts as a whole day, and no minutes left is 0.
- One error format for the whole API, the standard "problem details" (`application/problem+json`).
- Four guards inside `./mvnw verify`: code style, architecture rules, common bugs, and a coverage report.
- A GitHub Actions pipeline that runs the same command on every push.
- Protection on `main`: only a pull request whose pipeline passed gets in, for administrators too.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Changes reach `main` only through a pull request with a green pipeline | [Decision 0001](../decisions/0001-main-only-through-a-green-pull-request.md) | Every change needs a branch and a short wait |
| No format-after-edit hook | It would start Maven after every edit, and the full check catches anything missed | Formatting is a command to run before each commit |
| Palantir code style, through Spotless | It runs on Java 17; the newest google-java-format needs Java 21 | None |
| Spring's validation starter | Input rules sit on the controller's parameters, not in its code | One more dependency |
| A service that only passes the call on | It sets the path later endpoints follow | One class that does little today |
| The split is reversed: the AI writes application code, the developer does the engineering around it | That side is new to the developer (L26 in the plan) | The guards and the pipeline were already built by the AI here |

## Result

The verifier passed all 8 of its checks in round 1.
The ninth, breaking a rule on purpose, was the developer's: a wrong rounding rule made 5 tests fail.

## Not done or not checked

- Only the unit tests were seen failing in the real project. The style, architecture and bug guards were each seen failing on a throwaway copy.
- Nobody has watched GitHub refuse a push to `main`; the protection was read back from its settings.
- Coverage is a report only, with no minimum.
- The pipeline runs on pushes, so pull requests from forks are not checked. This matters once the repository is public.
- `ApiExceptionHandler` answers every unexpected exception with status 500. Chunk 4 must make sure "not allowed" errors from Spring Security do not end up there.
