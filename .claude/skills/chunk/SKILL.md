---
name: chunk
description: Runs one unit of work (a "chunk") through a light five-step loop - Plan, Build, Check, Walkthrough, Note - and reports where the work stands. Use when starting, continuing or checking a chunk, when the developer says "next step", "where are we", "continue" or "start chunk X", or asks to build something in a project that has docs/workflow/profile.md.
argument-hint: "[status | start <chunk-id> | next]"
---

# The chunk loop

A chunk is one unit of work that ends in something the developer can run and see.
Every chunk moves through five steps, in order.
The aim is working code of high quality, built quickly, that the developer has read through and understands.

## Always do this first

1. Read `docs/workflow/profile.md`. If it does not exist, this project is not set up for the loop: say so and stop.
2. Read `docs/chunks/STATUS.md`. It says which chunk is active, which step it is on, and what it is waiting for.
3. Work out what is being asked from `$ARGUMENTS` and the developer's message:
   - nothing, or `status`: report the active chunk, its step, and what it is waiting for. Change nothing.
   - `start <chunk-id>`: begin that chunk at step 1. Refuse if another chunk is still open.
   - `next`, or a message that finishes a step: move to the next step.
4. Read the one step file for the current step from the table below. Do not read the others.

## The five steps

| Step | File to read | It ends when |
|---|---|---|
| 1 Plan | `${CLAUDE_SKILL_DIR}/steps/1-plan.md` | The developer says yes to the plan |
| 2 Build | `${CLAUDE_SKILL_DIR}/steps/2-build.md` | The developer's part and the AI's part are written, and the full check passes |
| 3 Check | `${CLAUDE_SKILL_DIR}/steps/3-check.md` | The independent verifier returns PASS |
| 4 Walkthrough | `${CLAUDE_SKILL_DIR}/steps/4-walkthrough.md` | The walkthrough is given, and the developer says to move on |
| 5 Note | `${CLAUDE_SKILL_DIR}/steps/5-note.md` | The chunk's one note is finished and the chunk is closed |

The developer is needed three times: to agree the plan, to write their part, and to read the walkthrough.
Do everything else without stopping.

## Rules that hold in every step

- **Never store what the developer says in chat.** No answers, quotes or transcripts in any file. Write down the decision, not the conversation.
- **Never quiz the developer.** Questions are offered for their own study. Do not ask for the answers, check them or wait for them.
- **One note per chunk.** `docs/chunks/<chunk-id>.md` is the only process file a chunk creates. Ask before adding any other kind of process file.
- **One chunk at a time.** No work from a later chunk is done early.
- **A chunk starts from a commit.** The working tree is clean before the build, and the starting commit is written in the status row. The verifier can only judge what a chunk changed if it can see where the chunk began.
- **The developer's part is theirs.** Do not write it unless they ask. Never edit a file listed in `docs/workflow/reserved-files.txt`, by any tool.
- **The guard's files are the developer's.** Never edit the two list files in `docs/workflow/`, anything in `.claude/hooks/`, `.claude/settings.json`, or the verifier's instructions. Give the exact text or command instead.
- **The builder never grades its own work.** The `chunk-verifier` agent does, and it is told nothing about how the work was built.
- **Facts are checked, not remembered.** Versions, limits and tool behaviour are confirmed in documentation before they are relied on.
- **Stop and ask** when something needs the developer's account, a secret, or a decision the plan did not cover.
- **Keep the process small.** When a step of this loop gets in the way, say so and suggest the change. When the same task has been done by hand three times, suggest making it a skill.

## Small changes

A small fix skips the loop: make the change, run the full check, and say what changed.
If it turns out to need a design decision, stop and make it a chunk.

## Where things live

| Path | What it is |
|---|---|
| `docs/workflow/profile.md` | This project's commands, standards and record locations |
| `docs/workflow/reserved-files.txt` | Files only the developer may edit right now |
| `docs/workflow/verifier-commands.txt` | The exact commands the verifier may run |
| `docs/chunks/STATUS.md` | One row per chunk: where it stands |
| `docs/chunks/<chunk-id>.md` | The chunk's one note |

## The status row

`| Chunk | Step | Waiting for | Starts from | Note |`

A new conversation must be able to continue from this row and the chunk's note.
There is no log: the history is in git.
