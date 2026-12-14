# Chunk W0 - Record

Closed on 14 Dec 2026 by the developer's decision, with some gates not passed.
This file says plainly which.

## What exists now

- The `chunk` skill: one short file and one file per step.
- The guard: a hook that refuses AI edits to reserved files and to its own files, and holds the verifier to a fixed list of commands. 44 unit tests.
- The verifier agent: read-only, told nothing about how the work was built.
- A permission rule that refuses reads of secret files.
- The status file, the project profile, the two list files, the repeat log.
- The workflow's own repository, `xlr8`, private on GitHub, kept in step by one sync script.
- This repository, private on GitHub.

## Decisions

The design decisions and their reasons are in the Design section of `brief.md`.
All six were delegated to the AI by the developer, recorded in `answers.md`.

Decisions made after the brief:

| Decision | Whose | Why | What it gave up |
|---|---|---|---|
| The AI wrote the guard's rules and the verifier's instructions | Developer | His writing time belongs on the application, not on workflow tooling | No file in W0 was written by him, so step 2 was dropped |
| The developer's files are application code only, from now on | Developer | Same reason | He reads the workflow's tooling but does not practise writing it |
| Chunk 0's brief was opened while W0 was still open | Developer | To get to the application sooner | The "one chunk at a time" rule, once |
| The workflow got its own repository now, not after the product | Developer | He wants its progress committed and pushed as it happens | One sync command after each chunk |
| Both GitHub repositories were created private | AI | Making something public cannot be fully undone; private to public is one click | Nothing; the developer can change it at any time |
| W0 closed after three verifier rounds without a single PASS | Developer | The toy run had already shown what it was for | Acceptance check 11 is not met as written |

## Gates that were not passed

| Gate | State |
|---|---|
| Step 2: the developer's own files written by him | Dropped. The AI wrote them at his request. |
| Step 4: PASS from the verifier | Not passed. Round 1 FAIL (deliberate bug), round 2 NOT VERIFIED (his file uncommitted), round 3 FAIL (the AI's records commit sat inside the toy's range). Each of the five toy checks passed on evidence at least once. |
| Step 4: the developer's explain-back | Not written. One question was asked twice in chat and not answered before he closed the chunk. |
| Step 5: the developer's learning notes | Not written. |

## Acceptance checks

13 of 16 are met: 10 live, 3 by hand runs of the guard script only.
Not met: check 3 (never run, the list was never emptied), check 11 (no single PASS report), check 16 (the toy chunk did not leave a file for every step).
The full table is in `acceptance-checks.md`.

## Not verified on this machine

- Whether the guard blocks when Node cannot start at all. The setting that forces this needs a newer version of the app's command-line tool, and it is not in the settings file.
- Whether the guard stays out of the way in a different project, run live. A hand run says yes.

## The toy chunk

Kept, not deleted.
`examples/toy-chunk/` and `docs/chunks/T0-toy/` stay as the worked example of a verifier run, with its three reports.
The reserved line for `owner-note.txt` stays in the list until the developer next edits that file.
