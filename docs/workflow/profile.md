# Project profile

The facts about this project that the generic workflow needs.
The workflow's own files never name this project; they read this file.

## The project

A free community web app for tracking a long-term plan as a themed journey.
`docs/plan/PLAN.md` says what is built and in which chunks.
`docs/workflow/WORKFLOW.md` explains the workflow.

## The developer

Backend developer.
Strong in core Java and in .NET, with years of writing application code.
New to the engineering around the code: build tooling, pipelines, containers and deployment.
Knows Spring Boot from coursework, and is building a full project in it from scratch for the first time.
Writes plain JavaScript.
New to building skills, agents and hooks beyond one published plugin.

## The split

The AI writes the application code and its tests.
The developer does the engineering around it: the build file, the quality guards, the pipeline, containers, migrations, deployment, monitoring and security settings.
This side is new to the developer, so the AI guides it: what the piece is for, one small step at a time, and what to expect after each step.
The AI does not write these files unless asked.
The workflow's own tooling (skills, agents, hooks, scripts) is still written by the AI and read by the developer.
In stage 2 (chunks 5A, 6, 6A and 6B) the developer writes all the code, including tests, migrations and screens.
There the AI explains, sets the steps and reviews, and writes code only when asked.
The later chunks that put AI into the product keep their own split, described below.

## How the developer learns

By reading through what was built, at least once per chunk, and by studying a few interview-style questions alone.
The questions cover this project, how Spring Boot works inside, and the tools around it.
The developer may keep a short note of their own; nobody asks for it.

In the chunks that put AI into the product (5A, 6A, 6B, 11A, 12A, 17, 18, 19 in `docs/plan/PLAN.md`), the developer is learning how AI is integrated into software systems.
He has used AI tools to build for about a year, so the teaching is a fast walkthrough with exact definitions, and he asks when he is stuck.
That is a learning goal of its own: the concepts matter as much as the code.
The AI is the mentor there, and follows the `ai-mentor` skill.
The concepts and their order are in `docs/ai-learning/concept-map.md`.
The developer writes all the code that touches a model, and the AI writes code in those chunks only when asked.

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
