# Project profile

The facts about this project that the generic workflow needs.
The workflow's own files never name this project; they read this file.

## The project

A free community web app for tracking a long-term plan as a themed journey.
`docs/plan/PLAN.md` says what is built and in which chunks.
`docs/workflow/WORKFLOW.md` explains the workflow.

## The developer and the split

Who writes which part, and how the developer learns, is in `docs/plan/developer.md`.
That file, the plan and the chunk notes stay on the developer's computer and are not in this repository.

## Commands

| Purpose | Command | Since |
|---|---|---|
| Full check | `./mvnw verify` | 0 |
| Fix the code style, before each commit | `./mvnw spotless:apply` | 1 |
| Run the app | `./mvnw spring-boot:run`, then open `http://localhost:8080/actuator/health` | 0 |
| Guard check, after any change to the guard | `node --test .claude/hooks/guard-rules.test.js` | W0 |
| Toy chunk check | `node --test tools/toy-chunk/slugify.test.js` | W0, kept with the toy chunk as the worked example of a verifier run |
| Sync the workflow's own repository | `node ../xlr8/scripts/sync-from-project.js .` then commit and push in `../xlr8` | W0 |

The sync is run whenever a generic piece changes.
It also performs the "no project words" check on the generic pieces, and copies nothing if the check fails.

## Saving work

- Git, with small commits.
- Conventional-commit messages: `feat:`, `fix:`, `test:`, `refactor:`, `docs:`, `chore:`.
- No co-author lines.
- The AI commits only when the developer has asked for commits in that chunk.
- The developer commits their own reserved files.

## Standards

- Code and test standards: `docs/plan/PLAN.md` section 5.
- Design patterns and when they are allowed: `docs/plan/PLAN.md` section 6.

## Where records live

| Record | Place |
|---|---|
| Decision records | `docs/decisions/` |
| Patterns used | `docs/patterns.md` |
| Diagrams | `docs/diagrams/` |
| The developer's own notes, optional | `docs/learning-log.md` |
| The AI concepts to learn, and their state | `docs/ai-learning/concept-map.md` |
| AI terms, with exact definitions written by the mentor | `docs/ai-learning/glossary.md` |
| Each tile's plan, its ticked steps, and the journal of decisions, issues and successes | `tools/build-tracker/tracker.json`. The AI ticks a step when it is done and adds a journal entry when a decision is taken, an issue appears or is solved, or something succeeds. |

## Never in the repository

- `HANDOFF-full.md`
- Any secret: `.env` files, keys, passwords, client secrets.

## Project words

Whole words that must not appear in the generic pieces listed in `generic-pieces.txt`:

java, spring, maven, star, stars, theme, themes, tracker, astro, nebula, evolution
