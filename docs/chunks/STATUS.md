# Chunk status

One row per chunk.
This file says where the work stands; each chunk's folder says what happened.
A row changes in the same change as the step's file.

| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |
|---|---|---|---|---|---|---|
| W0 - workflow foundation | full | **Done** (closed 14 Dec 2026) | Closed by the developer with gates open: no single verifier PASS, no explain-back, no learning notes. 13 of 16 acceptance checks met. See `W0-workflow-foundation/record.md`. | Nobody | 3 on the toy chunk | see `git log` |
| 0 - project skeleton | full | 4 - Verify | PASS from the independent verifier: **met** in round 2. Your explain-back in writing: two of three questions answered. | **You**: the debugging question in `00-project-skeleton/explain-back.md`, asked again with its context. A guess is fine, or ask for the explanation. | 2 | Build starts from `0f21fc4`. The generated project is `9be6f49`. |

## Log

- 13 Dec 2026 - W0 step 1 (Brief) passed. The six design questions were delegated to the AI, recorded in `answers.md`. The developer agreed the design, the split and the acceptance checks.
- 13 Dec 2026 - W0 step 2 (Your turn) opened. The AI's share is written: the guard's tests and wrapper, the `chunk` skill, the profile, and the toy chunk's tests. The guard is not switched on yet.
- 14 Dec 2026 - W0 step 2 dropped at the developer's request: the AI wrote `guard-rules.js` and `chunk-verifier.md`. Reason and his words are in `answers.md`.
- 14 Dec 2026 - W0 step 3 (Build) passed: the full check reports 44 tests, 44 passed. The guard script was also run directly on sample calls; results are in `your-turn.md`.
- 14 Dec 2026 - W0 step 4 (Verify) opened. The verifier agent could not be launched in the conversation that created it, so the toy run needs a new conversation. The guard is still not switched on.
- 14 Dec 2026 - The developer switched the guard on. It took effect in the same conversation, and so did the verifier agent. Live results: 9 of 16 acceptance checks pass, 3 are shown by hand runs of the script only, 4 are not run yet. Toy verifier round 1 returned FAIL on the deliberately broken file, and marked two checks NOT VERIFIED for want of a committed starting point.
- 14 Dec 2026 - At the developer's request the AI committed the pending work, including the developer's changes to the settings file and the reserved list. The reserved toy file was left for the developer, because the guard refuses AI commands that name it.
- 14 Dec 2026 - Toy verifier round 2, from a committed starting point: every check on the code passed, and the authorship check stayed NOT VERIFIED.
- 14 Dec 2026 - The workflow got its own repository, `xlr8`, private on GitHub, at the developer's request. It is a synced copy; this repository stays the source of truth. See `WORKFLOW.md` section 7.
- 14 Dec 2026 - This repository was created on GitHub as private and pushed, at the developer's request.
- 14 Dec 2026 - Toy verifier round 3, after the developer committed his own file: authorship passed; "no outside changes" failed, because the AI's records commit sat inside the toy's range. Three rounds without a PASS, so the loop stops and the decision goes to the developer.
- 14 Dec 2026 - Chunk 0 step 1 (Brief) opened at the developer's request, while W0 waits. The brief holds the concept and four design questions; the design is not revealed yet.
- 14 Dec 2026 - W0 closed by the developer's decision after three verifier rounds. Steps 5 and 6 written by the AI: `record.md`, `recall.md`, `retro.md`. The one improvement: a chunk starts from a commit, and the developer's files are committed before the build. The developer also said yes to the AI committing its own work.

- 14 Dec 2026 - Chunk 0: all four design questions and both plan confirmations delegated to the AI, recorded in `00-project-skeleton/answers.md`. The design, the split and 12 acceptance checks are in the brief. Waiting for the developer to agree and generate the project.
- 15 Dec 2026 - Chunk 0: the developer asked to start the Spring Boot setup. The check that plan decision L25 asks for is done and written in the brief: Spring AI 2.1.0 is built on Spring Boot 4.2.0, so 4.2.0 stays. Still step 1, waiting on the developer to do "Your part, step by step".
- 16 Dec 2026 - The project and the product were renamed from Astro Tracker to Evolution, at the developer's request. `PLAN.md` moved to `docs/plan/` and `WORKFLOW.md` to `docs/workflow/`; `docs/README.md` says what each folder holds. Records written before this day keep the old name and paths. The generated Spring Boot project was copied in unchanged and waits for the developer's commit.
- 16 Dec 2026 - The developer committed the generated project (`9be6f49`) and moved the toy chunk to `tools/toy-chunk/`. The build tracker moved to `tools/build-tracker/`. The folder on disk is still to be renamed to `evolution`.
- 16 Dec 2026 - The developer had filled in the name and description in `pom.xml`, but in the separate `evolution-generated` folder. At the developer's request the AI copied that file in; those two lines are the only change. `./mvnw verify` passes with it. The folder on disk is now named `evolution`.
- 16 Dec 2026 - Chunk 0 steps 1 and 2 passed. The developer ran the app, saw the status `UP` at the health address, and committed `pom.xml` (`125e700`). Doing this part counts as agreeing to the design, the split and the acceptance checks. Step 3 (Build) opened.
- 16 Dec 2026 - Chunk 0 step 3 (Build) passed: `./mvnw verify` reports 3 tests, 3 passed. The closed-address test was also run with every Actuator address opened on purpose, and it failed as it should. Step 4 (Verify) opened.
- 16 Dec 2026 - Chunk 0 verifier round 1: NOT VERIFIED, with 11 checks passed, none failed and one not verified. Check 12 needs `git ls-files`, which the guard refused because it is not on the verifier's command list. See `00-project-skeleton/verify-1.md`. The explain-back questions were asked: what each top-level file is for, why the app answers on port 8080 with no server code, and where to look when the app stops with "Failed to configure a DataSource".
- 16 Dec 2026 - Chunk 0 verifier round 2: PASS, 12 of 12, after the developer added `git ls-files HANDOFF-full.md` to the verifier's command list (`f785952`). See `00-project-skeleton/verify-2.md`. Only the explain-back is left in step 4.
- 16 Dec 2026 - Chunk 0 explain-back: the questions on the files and on the web server were answered right. The debugging question is open, because it did not say what chunk 2 is. It was asked again with that context.
