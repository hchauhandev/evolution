# Verification report

Overall verdict: NOT VERIFIED
Checks: 11 PASS, 0 FAIL, 1 NOT VERIFIED
Inputs missing: none

## Checks

### 1. `./mvnw verify` finishes successfully.
Verdict: PASS
Evidence: `./mvnw verify` -> `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`, then `BUILD SUCCESS`, `Finished at: 2026-12-16T22:14:24+05:30`.
Note: This was an incremental run, not a clean build. Both compile steps printed `Nothing to compile - all classes are up to date.`

### 2. A test in the project asserts that `GET /actuator/health` answers with status 200 and a body whose status is `UP`, and it passes in that run.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\src\test\java\io\github\hchauhandev\evolution\ActuatorExposureTests.java:30-32`: `mockMvc.perform(get("/actuator/health"))` `.andExpect(status().isOk())` `.andExpect(jsonPath("$.status").value("UP"));`
Run from check 1: `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 ... ActuatorExposureTests`. The class holds exactly two tests.

### 3. A test in the project asserts that `GET /actuator/env` answers with status 404, and it passes in that run.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\src\test\java\io\github\hchauhandev\evolution\ActuatorExposureTests.java:37`: `mockMvc.perform(get("/actuator/env")).andExpect(status().isNotFound());`
It is the second of the two tests in the `ActuatorExposureTests` result quoted in check 2.

### 4. `pom.xml` names `spring-boot-starter-parent` version `4.2.0`, Java version `17`, group `io.github.hchauhandev` and artifact `evolution`.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\pom.xml`
- line 7: `<artifactId>spring-boot-starter-parent</artifactId>`
- line 8: `<version>4.2.0</version>`
- line 11: `<groupId>io.github.hchauhandev</groupId>`
- line 12: `<artifactId>evolution</artifactId>`
- line 30: `<java.version>17</java.version>`

### 5. The only Spring Boot starters in `pom.xml` are the web one, the Actuator one and their test partners.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\pom.xml` has four dependencies:
- line 35: `spring-boot-starter-actuator`
- line 39: `spring-boot-starter-webmvc`
- line 43: `spring-boot-starter-test`, with `<scope>test</scope>` on line 44
- line 48: `spring-boot-starter-webmvc-test`, with `<scope>test</scope>` on line 49

Note: `spring-boot-starter-test` is the general test starter, not one named after the web or Actuator starter. I counted it as a test partner. If the check means only starters named `<starter>-test`, this line does not fit it.

### 6. The class with the `main` method is in the package `io.github.hchauhandev.evolution`.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\src\main\java\io\github\hchauhandev\evolution\EvolutionApplication.java:1`: `package io.github.hchauhandev.evolution;` and line 9: `public static void main(String[] args) {`. A search of `src` for `void main\(` found only this one.

### 7. `application.properties` sets `management.endpoints.web.exposure.include=health`.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\src\main\resources\application.properties:4`: `management.endpoints.web.exposure.include=health`

### 8. After `./mvnw verify`, `git status` shows no build output as changed or untracked.
Verdict: PASS
Evidence: `git status --short --branch`, run after the build, printed only `## main...origin/main [ahead 1]`. The build had written `target\evolution-0.0.1-SNAPSHOT.jar`. `.gitignore:24`: `target/`.

### 9. `pom.xml` and the class with the `main` method arrive in a commit that holds only generated files, made before the builder's commits.
Verdict: PASS
Evidence: `git log --stat -- pom.xml` and the same command for `EvolutionApplication.java` both show the file first arriving in `9be6f49` (`feat: add the generated Spring Boot project`, 2026-12-16 11:58:06). The first builder commit, `2222131`, is dated 22:05:05 the same day.
`git show --stat 9be6f49a0462ff9e5a3c2f2483743dceefe95b69` lists 7 files: `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd`, `pom.xml`, `EvolutionApplication.java`, `application.properties`, `EvolutionApplicationTests.java`.
Note: I read the full diff. It holds the Maven wrapper, a `pom.xml` with empty `<name/>` and `<description/>`, the bare application class, a one-line properties file and an empty `contextLoads` test. "Generated" is judged from that content; history cannot prove which tool produced it. `pom.xml` was later edited in `125e700` (name and description), also before the builder's commits.

### 10. `LICENSE` holds the MIT licence text, and `README.md` says how to start the app.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\evolution\LICENSE:1`: `MIT License`, followed by the permission grant (lines 5-10), the notice condition (12-13) and the warranty disclaimer (15-21).
`C:\Users\Harsh\Desktop\myproject\evolution\README.md:8`: `## Start the app`, line 16: `.\mvnw spring-boot:run`, line 22: `./mvnw spring-boot:run`.
Note: I did not run the start command; the check asks only that the README says how.

### 11. `docs/decisions/`, `docs/diagrams/`, `docs/patterns.md` and `docs/learning-log.md` exist.
Verdict: PASS
Evidence: A file listing of `docs/**/*` returned `docs\decisions\README.md`, `docs\diagrams\README.md`, `docs\patterns.md` and `docs\learning-log.md`. `git show`-style stats for `6c47ce5` (from `git log --stat`) show all four being added.

### 12. `HANDOFF-full.md` is not tracked by git.
Verdict: NOT VERIFIED
Evidence: none that settles it. `git ls-files` was refused by the guard.
Note: The command needed is `git ls-files` (or `git ls-files HANDOFF-full.md`, which should print nothing). `.gitignore:2` reads `HANDOFF-full.md`, but an ignore rule does not show that a file is untracked, because a file committed earlier stays tracked. I did not try another command in its place.

## Reserved files

| File | Exists | What the history shows |
|---|---|---|
| `tools/toy-chunk/owner-note.txt` | Yes | NOT VERIFIED as to who wrote it. It arrived alone in `8807bef` (2026-12-14, `chore: add the toy chunk's owner note`) as `examples/toy-chunk/owner-note.txt`, and was moved unchanged in `0e5262a` (2026-12-16 12:30). Neither is one of the builder's commits for this chunk. Every commit I viewed has the same author, `hchauhandev`, so the author field does not separate developer from builder. |

The list names no application code file for this chunk. No acceptance check asks for this section, so it is not counted above.

## Commands refused

- `git ls-files` - needed for check 12
- `git log --stat --format="%H %an <%ae> %ad %s"` - a first look at the history, not needed for any one check. I then used plain `git log --stat` and `git show`, which my instructions name as permitted and the guard accepted; checks 9 and 11 and the reserved-files section rest on those.
