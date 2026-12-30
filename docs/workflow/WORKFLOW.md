# XLR8 - the AI workflow

Drafted 13 Dec 2026.
Made lighter on 16 Dec 2026, after chunk 0 showed that the first version wrote down too much and stopped too often.

This file describes how AI is used to build Evolution.
What gets built is in the build plan.
The plan and the chunk notes stay on the developer's computer and are not in this repository.
The workflow is meant to be lifted out later into its own GitHub project that other people can use on any stack.

## 1. What it is for

Two results at once:

- production-quality code, built quickly;
- a developer who has read through what was built, and understands what it is and how it works.

It is a set of instruction files for the AI plus one safety script.
It is not a separate program, and nothing runs in the background.

## 2. The five steps

Every chunk in the plan goes through the same five steps.

| Step | What happens | Your part |
|---|---|---|
| 1. Plan | A short plan in chat: what we build, the idea behind it, the real choices, and who writes what | Say yes, or change it |
| 2. Build | You do the part worth learning; the profile says which part that is. The AI does the rest, in small commits. | Do your part |
| 3. Check | The tests run, and a separate AI checks the work against the "done" list | Nothing, unless something fails |
| 4. Walkthrough | The AI takes you through the files: what each one does and why. It ends with a few interview-style questions for you to study alone. | Read it, and ask anything |
| 5. Note | One short file: what was built and the key decisions | Nothing |

Then the next chunk starts, when you say so.

A small fix skips the loop: the change is made, the full check runs, and you are told what changed.

## 3. The rules behind it

1. **What you say in chat is not stored.** Decisions are written down, conversations are not.
2. **No quizzes.** The interview questions are yours to study. Nobody asks for the answers or checks them.
3. **One short note per chunk.** No other process files.
4. **Setup is asked for once, in the plan.** Accounts, secrets and allowed commands do not stop the work halfway.
5. **The builder never grades its own work.** A separate agent that has not seen the build does.
6. **Enforce with hooks, ask with instructions.** An instruction is usually followed; a hook always runs. The set of hooks stays small.
7. **Facts come from documentation, not from memory.**
8. **Instruction files stay short.** Detail loads only when it is needed.
9. **Skills are extracted, not invented.** When the same task has been done by hand three times, the AI suggests making it a skill.

## 4. The pieces

| Piece | Kind | Purpose |
|---|---|---|
| `.claude/skills/chunk/` | Skill | Runs the five steps. One short main file, and one file per step that loads only for that step. |
| `.claude/agents/chunk-verifier.md` | Subagent, read-only | The independent check in step 3. It cannot edit files. |
| `.claude/hooks/guard.js` | Hook | Blocks AI edits to files reserved for you and to its own files, and limits the verifier to a fixed list of commands. |
| Secrets rule in `.claude/settings.json` | Permission rule | Refuses to read secret files. |
| `docs/workflow/profile.md` | Project profile | This project's commands and standards. |
| `docs/workflow/reserved-files.txt` | List, yours | Files the AI may not edit. |
| `docs/workflow/verifier-commands.txt` | List, yours | Commands the verifier may run. |
| `docs/chunks/STATUS.md` | State | One row per chunk: where it stands. |

Why you paste lines into the two lists yourself: a guard that the AI could switch off would protect nothing.

There is no hook that formats after each edit: it would start the build tool every time.
The format command is run before each commit, and the full check fails if it was forgotten.

## 5. Other skills, and where they help

| Skill | Used for |
|---|---|
| `senior-technical-advisor`, `business-tech-debate` | Decisions that deserve a second opinion |
| `engineering:architecture` | Writing decision records |
| `engineering:system-design` | Plans for design-heavy chunks (6, 7, 10, 12) |
| `engineering:testing-strategy` | The test plan |
| `code-review`, `simplify` | Code-level review |
| `security-review` | Chunks 4, 6 and 14 |
| `neon`, `neon-postgres` | The production database in chunk 3 |
| `engineering:deploy-checklist` | Chunks 3 and 14 |
| `qa` | Full test pass before launch in chunk 14 |
| `skill-creator` | Whenever a skill is created or changed |
| `ai-mentor` | The chunks that put AI into the product |

## 6. Keeping the workflow generic

1. **No project words in the workflow.** The `chunk` skill, the verifier and the hooks never mention this project or its stack. Anything project-specific is read from `docs/workflow/profile.md`.
2. **Two homes.** Generic pieces and project-specific skills are kept in separate folders.
3. **A check on every sync.** The sync script refuses to copy a generic piece that contains a project word.

## 7. Its own repository

The workflow is developed here, where it is used.
A clean copy of the generic pieces is kept in its own private GitHub repository, `xlr8`, and synced whenever one of them changes.
This repository stays the source of truth.

After the product is finished, you decide whether to publish it.
If yes:

| Stage | Proof it worked |
|---|---|
| Package it as a plugin, with a README and an eval suite | This project installs it from there and keeps working |
| Try it on a small project in a different stack | It works with only a new profile file |
| Check the name, then release version 1.0 under the MIT licence | A stranger can install it and run one chunk |

## 8. What you learn about AI, chunk by chunk

The table is in section 8 of the build plan.

## 9. Honest limits

- The guard fully stops the edit tools. For shell commands it refuses any command that names a reserved file, which catches accidents but is not a wall.
- The guard depends on Node being installed.
- The first version of this workflow made the developer prove understanding in writing before moving on. Studies suggest that answering questions helps learning more than reading does. That was dropped here because it made the work too slow; the self-study questions keep part of it, at the developer's own pace.

## 10. Sources

Gathered by research agents on 13 Dec 2026; not each one was opened again.

- Claude Code documentation on skills, subagents and hooks: https://code.claude.com/docs/en/skills.md , https://code.claude.com/docs/en/sub-agents.md , https://code.claude.com/docs/en/hooks-guide.md
- AI assistance and coding skill formation: https://www.anthropic.com/research/AI-assistance-coding-skills
- Explain before reveal: https://arxiv.org/abs/2410.08922
- Agents grading their own work: https://www.anthropic.com/engineering/harness-design-long-running-apps
- Instruction files that are too long: https://arxiv.org/abs/2602.11988
