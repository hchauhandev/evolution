# Chunk status

One row per chunk.
This file says where the work stands; each chunk's folder says what happened.
A row changes in the same change as the step's file.

| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |
|---|---|---|---|---|---|---|
| W0 - workflow foundation | full | 4 - Verify | The toy chunk run with the guard switched on, and the 16 acceptance checks recorded | **You**: commit your three changes yourself (`.claude/settings.json`, `docs/workflow/reserved-files.txt`, `examples/toy-chunk/owner-note.txt`), so the toy chunk has a committed starting point. Then the AI fixes the toy file and runs verifier round 2. Results so far are in `W0-workflow-foundation/acceptance-checks.md`. | 1 (toy: FAIL, as intended) | see `git log` |
| 0 - project skeleton | full | 1 - Brief | Your written answers, and your agreement to the design, the split and the acceptance checks | **You**: answer the four design questions and the three yes/no items in `00-project-skeleton/brief.md`. Chat is fine. | 0 | not committed yet |

## Log

- 13 Dec 2026 - W0 step 1 (Brief) passed. The six design questions were delegated to the AI, recorded in `answers.md`. The developer agreed the design, the split and the acceptance checks.
- 13 Dec 2026 - W0 step 2 (Your turn) opened. The AI's share is written: the guard's tests and wrapper, the `chunk` skill, the profile, and the toy chunk's tests. The guard is not switched on yet.
- 14 Dec 2026 - W0 step 2 dropped at the developer's request: the AI wrote `guard-rules.js` and `chunk-verifier.md`. Reason and his words are in `answers.md`.
- 14 Dec 2026 - W0 step 3 (Build) passed: the full check reports 44 tests, 44 passed. The guard script was also run directly on sample calls; results are in `your-turn.md`.
- 14 Dec 2026 - W0 step 4 (Verify) opened. The verifier agent could not be launched in the conversation that created it, so the toy run needs a new conversation. The guard is still not switched on.
- 14 Dec 2026 - The developer switched the guard on. It took effect in the same conversation, and so did the verifier agent. Live results: 9 of 16 acceptance checks pass, 3 are shown by hand runs of the script only, 4 are not run yet. Toy verifier round 1 returned FAIL on the deliberately broken file, and marked two checks NOT VERIFIED for want of a committed starting point.
- 14 Dec 2026 - Chunk 0 step 1 (Brief) opened at the developer's request, while W0 waits. The brief holds the concept and four design questions; the design is not revealed yet.
