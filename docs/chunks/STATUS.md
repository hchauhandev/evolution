# Chunk status

One row per chunk.
This file says where the work stands; each chunk's folder says what happened.
A row changes in the same change as the step's file.

| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |
|---|---|---|---|---|---|---|
| W0 - workflow foundation | full | 2 - Your turn | Your two files written by you, and the 44 guard tests passing | **You**: write `.claude/hooks/guard-rules.js` and `.claude/agents/chunk-verifier.md`, following `W0-workflow-foundation/your-turn.md`. | 0 | none yet; repository created 13 Dec 2026, nothing committed |

## Log

- 13 Dec 2026 - W0 step 1 (Brief) passed. The six design questions were delegated to the AI, recorded in `answers.md`. The developer agreed the design, the split and the acceptance checks.
- 13 Dec 2026 - W0 step 2 (Your turn) opened. The AI's share is written: the guard's tests and wrapper, the `chunk` skill, the profile, and the toy chunk's tests. The guard is not switched on yet.
