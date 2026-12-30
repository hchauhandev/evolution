# Chunk 0 - Project skeleton

Started 14 Dec 2026.

## What was built

A Spring Boot app that starts and answers at `http://localhost:8080/actuator/health`.

- The generated project: `pom.xml`, the Maven Wrapper, the main class, the settings file.
- Only the health address is open over the web, and two tests guard that.
- `README.md`, the MIT `LICENSE`, and the folders for decisions and diagrams.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| Spring Boot 4.2.0 | Spring AI 2.1.0 is built on it. Spring AI 2.0.x is for Boot 4.0 and 4.1. Checked 15 Dec 2026. | None |
| Maven, with the Maven Wrapper | It matches the course, and nobody has to install Maven | None |
| Java 17 now, Java 25 at the deploy chunk | Java 17 is what is installed here | One upgrade later |
| The app sits at the top of the repository | One app, and every tool looks there first | A second app would need a move |
| Base package `io.github.hchauhandev.evolution` | The accepted form for someone without their own domain | Renaming it later touches every file |
| Only the Web and Actuator starters | Each starter changes how the app behaves, so each is added in the chunk that sets it up | None |
| Actuator's health address, not a hand-written one | The hosting platform needs it in chunk 3 anyway | None |

## Result

The verifier passed all 12 checks in round 2.
Round 1 could not test one of them, because a command was missing from its list.

## Before the repository goes public

- Turn on GitHub's secret scanning. It is automatic and free on public repositories; push protection is still to be checked.
- Decide what to do about old process notes in the git history. They include dictated answers and full paths from this machine.
