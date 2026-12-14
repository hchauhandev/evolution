# Chunk status

One row per chunk.
This file says where the work stands; each chunk's folder says what happened.
A row changes in the same change as the step's file.

| Chunk | Lane | Step | Gate | Waiting on | Verifier rounds | Last commit |
|---|---|---|---|---|---|---|
| W0 - workflow foundation | full | 4 - Verify | The toy chunk run with the guard switched on, and the 16 acceptance checks recorded | **You**: decide whether W0 closes with the toy run as it stands (three rounds, no single PASS, reasons in `W0-workflow-foundation/acceptance-checks.md`), and answer the one explain-back question asked in chat on 14 Dec 2026. Then the AI writes the record and the retro. | 3 (toy: FAIL as intended; NOT VERIFIED on authorship; FAIL because the AI committed other work inside the toy's range) | see `git log` |
| 0 - project skeleton | full | 1 - Brief | Your written answers, and your agreement to the design, the split and the acceptance checks | **You**: answer the four design questions and the three yes/no items in `00-project-skeleton/brief.md`. Chat is fine. | 0 | not committed yet |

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
