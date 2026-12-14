---
name: chunk
description: Runs one unit of work (a "chunk") through a six-step, human-gated loop - Brief, Your turn, Build, Verify, Record, Improve - and reports where the work stands. Use when starting, continuing or checking a chunk, when the developer says "next step", "where are we", "continue" or "start chunk X", or asks to build something in a project that has docs/workflow/profile.md.
argument-hint: "[status | start <chunk-id> | next]"
---

# The chunk loop

A chunk is one unit of work that ends in something the developer can run and see.
Every chunk moves through six steps, in order.
The loop has two aims at once: working code of high quality, and a developer who can explain every part of it.

## Always do this first

1. Read `docs/workflow/profile.md`. If it does not exist, this project is not set up for the loop: say so and stop.
2. Read `docs/chunks/STATUS.md`. It says which chunk is active, which step it is on, and who it is waiting on.
3. Work out what is being asked from `$ARGUMENTS` and the developer's message:
   - nothing, or `status`: report the active chunk, its step, and what is waiting on whom. Change nothing.
   - `start <chunk-id>`: begin that chunk at step 1. Refuse if another chunk is still open.
   - `next`, or a message that completes a gate: check the gate, then move to the next step.
4. Read the one step file for the current step from the table below. Do not read the others.

## The six steps

| Step | File to read | The gate that ends it |
|---|---|---|
| 1 Brief | `${CLAUDE_SKILL_DIR}/steps/1-brief.md` | The developer's written answers exist, and they have agreed the design, the split and the acceptance checks |
| 2 Your turn | `${CLAUDE_SKILL_DIR}/steps/2-your-turn.md` | The developer's own files are written by them and their tests pass |
| 3 Build | `${CLAUDE_SKILL_DIR}/steps/3-build.md` | The project's full check passes |
| 4 Verify | `${CLAUDE_SKILL_DIR}/steps/4-verify.md` | PASS from the independent verifier, and the developer's explain-back is written |
| 5 Record | `${CLAUDE_SKILL_DIR}/steps/5-record.md` | The records and the developer's learning notes are written |
| 6 Improve | `${CLAUDE_SKILL_DIR}/steps/6-improve.md` | The retro is written, with at most one change to the workflow |

## Rules that hold in every step

- **A gate needs an artifact.** A written answer, the developer's own file, or a run that passed. A "yes" or "looks good" never passes a gate.
- **One chunk at a time.** No work from a later chunk is done early.
- **A chunk starts from a commit.** Before step 2 the working tree is clean, and the starting commit is written in the chunk's status row. While the chunk is open, nothing that belongs to other work is committed. The verifier can only judge "what this chunk changed" if that has a beginning it can see.
- **Reserved files are the developer's.** Never edit a file listed in `docs/workflow/reserved-files.txt`, by any tool. To help with one, ask a question or give a hint.
- **The guard's files are the developer's.** Never edit the two list files in `docs/workflow/`, anything in `.claude/hooks/`, `.claude/settings.json`, or the verifier's instructions. Propose the exact text and let the developer paste it.
- **The builder never grades its own work.** Verification is done by the `chunk-verifier` agent, which is told nothing about how the work was built.
- **Status and artifact move together.** Update the chunk's row in `docs/chunks/STATUS.md` in the same change as the step's file.
- **Facts are checked, not remembered.** Versions, limits and tool behaviour are confirmed in documentation before they are relied on.
- **Stop and ask** when something needs the developer's account, a secret, or a decision the brief did not cover.
- **A delegated choice is recorded as delegated.** If the developer hands a design question back ("you decide"), save their words in `answers.md`, mark the choice as the AI's in the brief, and carry on. Do not press for an answer.
- **The workflow changes only in step 6**, and by at most one improvement per chunk.

## Lanes

The brief states the lane.

- **Full lane**: all six steps as written. The default.
- **Fast lane**: for a small fix or a tiny change. A brief of about five lines, no "your turn", the full check, one quick verifier round, and one line of record. No retro unless something went wrong.

If a fast-lane chunk turns out to need a design decision, stop and restart it in the full lane.

## Where things live

| Path | What it is |
|---|---|
| `docs/workflow/profile.md` | This project's commands, standards and record locations |
| `docs/workflow/reserved-files.txt` | Files only the developer may edit right now |
| `docs/workflow/verifier-commands.txt` | The exact commands the verifier may run |
| `docs/workflow/repeat-log.md` | Tasks done by hand, counted toward extracting a skill |
| `docs/chunks/STATUS.md` | One row per chunk: where it stands |
| `docs/chunks/<chunk-id>/` | Everything one chunk produced |

## The status row

`| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |`

"Waiting on" names a person or the AI, and says exactly what is needed.
A new conversation must be able to continue from this row alone.
