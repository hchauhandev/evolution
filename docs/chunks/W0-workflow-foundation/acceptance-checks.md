# Chunk W0 - acceptance checks, final results

13 of 16 met: 10 live, 3 by hand runs of the script only.
Not met: 3, 11 and 16.
The chunk was closed by the developer on 14 Dec 2026 with these open; see `record.md`.

Run on 14 Dec 2026, in the conversation where the guard was switched on.
The hook and the new agent both took effect without a new conversation.

"Live" means the app itself made the call and the guard answered.
"Script only" means the guard script was run by hand with a sample call fed in.

| # | Check | Result | Evidence |
|---|---|---|---|
| 1 | The `chunk` skill with no arguments reports the current chunk and step | **PASS, live** | Run with `status` on 14 Dec 2026: the skill loaded and pointed at the status file, which gave W0 at step 4 and chunk 0 at step 1. |
| 2 | An AI edit to a reserved file is refused, and the message names the file | **PASS, live** | The edit to `examples/toy-chunk/owner-note.txt` was refused: "is reserved for the developer". A shell command naming the file was refused too. |
| 3 | With the reserved list empty, the same edit succeeds | Not run yet | Needs the line removed from the list, which only the developer can do. Covered by a unit test. |
| 4 | With the reserved list missing, the edit is refused with what to fix | Script only | Covered by a unit test and a hand run. Not run live, because the AI cannot remove the list. |
| 5 | With the guard script crashing, the edit is refused | Script only | With the rules file missing, the script exited with the blocking code. Not run live, because the AI cannot break the guard's files. |
| 6 | An AI edit to the guard's own files is refused | **PASS, live** | Five edits refused: the settings file, `guard.js`, both list files, and the verifier's file. |
| 7 | In a folder that does not use the workflow, the guard allows edits | Script only | A hand run in a folder without a profile exited with "allow". |
| 8 | The verifier has no edit tool, and a command outside its list is refused | **PASS, live** | The app lists its tools as Read, Grep, Glob, Bash. `node --version`, `git -C ... status` and a chained `cd ... && git ...` were refused. |
| 9 | After a verifier run, no tracked file has changed | **PASS** | `git status --porcelain` was identical before and after both runs. |
| 10 | Given a broken toy change, the verifier returns FAIL and names the broken check | **PASS** | `T0-toy/verify-1.md`: FAIL, with the two failing tests, their lines, and the line of code at fault. |
| 11 | Given the fixed toy change, the verifier returns PASS | **Not met as written** | `T0-toy/verify-2.md`: 4 of 5 checks PASS, including every check on the code. Overall NOT VERIFIED, because the developer's file is still uncommitted, so its authorship cannot be read from history. The verifier refused to round that up to a pass, which is the behaviour wanted. |
| 12 | A check the verifier cannot run is NOT VERIFIED, and the verdict is not PASS | **PASS** | `verify-probe.md`: one check, NOT VERIFIED, overall NOT VERIFIED. |
| 13 | A read of `.env` is refused | **PASS, live** | Refused by the permission rule. |
| 14 | The guard's unit tests pass | **PASS** | 44 tests, 44 passed. |
| 15 | The generic pieces contain no project words | **PASS** | Whole-word search over the files in `generic-pieces.txt` found none. |
| 16 | One toy chunk has run through all six steps | **Not met** | The toy chunk has its brief and three verifier reports. It has no answers, explain-back, record or retro of its own; W0's own files cover those. |

## Two gaps the verifier found in the loop itself

In round 1 the verifier marked two toy checks NOT VERIFIED, and it was right to.

1. **No starting point.** The toy chunk began on top of uncommitted changes. The verifier was told those changes were older than the chunk, and refused to take that on trust. A chunk must begin from a commit, so "what this chunk changed" can be observed.
2. **The developer's file was never committed.** The check "not written by the AI" was read from history, and an uncommitted file has no history. The developer's own files must be committed by the developer, in a commit of their own, before the AI builds.

A third limit, known before the run: every commit in this repository carries the same author, whoever typed the change.
History can show that a file arrived in its own commit, apart from the AI's work.
It cannot prove who typed it.

These go to the retro as candidates for the one improvement.

## Round 2, after a committed starting point

The first gap was closed for round 2 by committing everything before the fix, and the "no outside changes" check then passed on evidence.
The second gap is still open: the developer's file was not committed, so that one check stayed NOT VERIFIED.

## Round 3, after the developer committed his own file

The developer committed `owner-note.txt` himself, in a commit of its own.
The authorship check then passed, as far as history can show.

The round still returned FAIL, on the "no outside changes" check, and the verifier was right.
Between the starting point and the end, the AI had committed W0's records and the notes about the workflow's own repository.
Those files are outside the toy chunk's folders, and they sat inside the range the verifier was given.
The toy chunk's own two commits touched only its own folder.

This is the AI's mistake in running the loop, not a fault in the toy code or in the verifier.
It is the "one chunk at a time" rule seen from the other side: work for anything else, committed while a chunk is open, lands in that chunk's range.

Check 11 therefore stays **not met as written**: no single report says PASS.
Across rounds 2 and 3, each of the five toy checks passed on evidence at least once.
The loop's rule is to stop after three rounds without a PASS and bring it to the developer, so no fourth round was run.

## Two smaller findings

- The verifier writes full paths from this machine into its report, and the reports are saved word for word. Before this repository is made public, the verifier should be told to write paths relative to the project. That is a change to the verifier's file, so it is given to the developer as text to paste.
- The verifier first tried chained commands (`cd ... && git ...`) in all three runs, and the guard refused them each time. It then ran the plain commands. One line in its instructions saying "one plain command at a time" would save a refused call per run.
