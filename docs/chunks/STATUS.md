# Chunk status

One row per chunk.
This file says where the work stands; each chunk's folder says what happened.
A row changes in the same change as the step's file.

| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |
|---|---|---|---|---|---|---|
| W0 - workflow foundation | full | 4 - Verify | The toy chunk run with the guard switched on, and the 16 acceptance checks recorded | **You**: run the three commands in `W0-workflow-foundation/your-turn.md` (switch the guard on, create and reserve the toy file), then open a new conversation and say "continue". | 0 | see `git log` |

## Log

- 13 Dec 2026 - W0 step 1 (Brief) passed. The six design questions were delegated to the AI, recorded in `answers.md`. The developer agreed the design, the split and the acceptance checks.
- 13 Dec 2026 - W0 step 2 (Your turn) opened. The AI's share is written: the guard's tests and wrapper, the `chunk` skill, the profile, and the toy chunk's tests. The guard is not switched on yet.
- 14 Dec 2026 - W0 step 2 dropped at the developer's request: the AI wrote `guard-rules.js` and `chunk-verifier.md`. Reason and his words are in `answers.md`.
- 14 Dec 2026 - W0 step 3 (Build) passed: the full check reports 44 tests, 44 passed. The guard script was also run directly on sample calls; results are in `your-turn.md`.
- 14 Dec 2026 - W0 step 4 (Verify) opened. The verifier agent could not be launched in the conversation that created it, so the toy run needs a new conversation. The guard is still not switched on.
