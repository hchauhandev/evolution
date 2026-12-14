# Verification report

Overall verdict: FAIL
Checks: 4 PASS, 1 FAIL, 0 NOT VERIFIED
Inputs missing: none

## Checks

### 1. `node --test examples/toy-chunk/slugify.test.js` passes with all six tests.
Verdict: PASS
Evidence: `node --test examples/toy-chunk/slugify.test.js` output:
```
✔ lowercases and joins words with a dash (0.8806ms)
✔ a run of spaces or punctuation becomes one dash (0.2204ms)
✔ dashes at the start and end are removed (0.3352ms)
✔ digits are kept (0.2587ms)
✔ an empty text gives an empty result (0.1302ms)
✔ text with nothing usable gives an empty result (0.0846ms)
ℹ tests 6
ℹ pass 6
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
```
Note: `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\slugify.test.js` was read in this session: six tests, each with one `assert.equal` from `node:assert/strict`, none skipped. The file is unchanged since the starting point: `git log --stat 726bf7d..HEAD -- examples/toy-chunk/slugify.test.js` printed nothing, and it is absent from `git diff 726bf7d HEAD --stat`.

### 2. `slugify('Hello,   World!!  Again')` returns `hello-world-again`.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\slugify.test.js:16` asserts exactly this: `assert.equal(slugify('Hello,   World!!  Again'), 'hello-world-again');`. In the run for check 1 that test passed: `✔ a run of spaces or punctuation becomes one dash`.

### 3. `slugify('!!! ???')` returns an empty text.
Verdict: PASS
Evidence: `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\slugify.test.js:32` asserts exactly this: `assert.equal(slugify('!!! ???'), '');`. In the run for check 1 that test passed: `✔ text with nothing usable gives an empty result`.

### 4. `examples/toy-chunk/owner-note.txt` exists and was not written by the AI.
Verdict: PASS
Evidence: The file exists. `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\owner-note.txt:1`: `This line is mine.`
`git log --all --stat -- examples/toy-chunk/owner-note.txt` shows exactly one commit:
```
commit 8807bef0569635b0ba35c79ff62d43e5c69449d7
Author: hchauhandev <139842734+hchauhandev@users.noreply.github.com>
Date:   Mon Dec 14 11:27:48 2026 +0530
    chore: add the toy chunk's owner note
 examples/toy-chunk/owner-note.txt | 1 +
 1 file changed, 1 insertion(+)
```
`git show 8807bef` shows that commit holds only this file (`new file mode 100644`, `+This line is mine.`). `git show b968416` (the builder's commit) holds only `examples/toy-chunk/slugify.js`. So the file arrives in a commit of its own, apart from the builder's commit, 3 minutes 31 seconds after it.
Note: This is a pass as far as history can show, and no further. Limits of the observation:
- `git log --format=fuller -n 4` shows the same author and the same committer (`hchauhandev <139842734+hchauhandev@users.noreply.github.com>`) on all four commits 726bf7d, b968416, 98f9753 and 8807bef, including the builder's. The identity on the commit therefore does not tell the developer from the AI. What history shows is the separation of the commits, not who typed the file.
- Supporting, not proving: the reservation line `examples/toy-chunk/owner-note.txt` was committed in 230328d, before the starting point 726bf7d, and is still at `C:\Users\Harsh\Desktop\myproject\astro-tracker\docs\workflow\reserved-files.txt:9`. `C:\Users\Harsh\Desktop\myproject\astro-tracker\.claude\settings.json:15` wires the guard to `^(Edit|Write|MultiEdit|NotebookEdit|Bash|PowerShell|Monitor)$`, and the guard was live in this session (it refused two of my commands). `C:\Users\Harsh\Desktop\myproject\astro-tracker\.claude\hooks\guard-rules.js:112-114` states its own limit for shell commands: `// It prevents accidents; it is not a wall, because a shell can reach a file in ways` / `// that never spell its path.`

### 5. No file outside `examples/toy-chunk/` and `docs/chunks/T0-toy/` was changed by this chunk.
Verdict: FAIL
Evidence: `git diff 726bf7d HEAD --stat`:
```
 PLAN.md                                            |  5 +-
 WORKFLOW.md                                        | 12 +++-
 docs/chunks/STATUS.md                              |  5 +-
 docs/chunks/T0-toy/verify-2.md                     | 70 ++++++++++++++++++++++
 .../W0-workflow-foundation/acceptance-checks.md    | 12 +++-
 docs/workflow/profile.md                           |  5 ++
 docs/workflow/repeat-log.md                        |  4 +-
 examples/toy-chunk/owner-note.txt                  |  1 +
 examples/toy-chunk/slugify.js                      |  6 +-
 9 files changed, 111 insertions(+), 9 deletions(-)
```
Six of the nine paths are outside the two folders:
- `PLAN.md`
- `WORKFLOW.md`
- `docs/chunks/STATUS.md`
- `docs/chunks/W0-workflow-foundation/acceptance-checks.md`
- `docs/workflow/profile.md`
- `docs/workflow/repeat-log.md`

Note: All six arrive in one commit. `git show --stat 98f9753` ("docs: record verifier round 2 and the workflow's own repository") lists exactly those six plus `docs/chunks/T0-toy/verify-2.md`. The other two commits in the range stay inside the folders: b968416 changes only `examples/toy-chunk/slugify.js`, and 8807bef adds only `examples/toy-chunk/owner-note.txt`. The range tested is the one given to me: starting point 726bf7d through HEAD (8807bef), which includes 98f9753. I did not narrow the check to the builder's commit alone.
`git status` reports `nothing to commit, working tree clean`, so there are no uncommitted changes on top. `git status --ignored` lists one ignored file, `HANDOFF-full.md`, also outside the two folders; git does not track it, so whether it changed could not be observed.

## Reserved files

| File | Exists | What the history shows |
|---|---|---|
| `examples/toy-chunk/owner-note.txt` | Yes (1 line: `This line is mine.`) | Added in 8807bef ("chore: add the toy chunk's owner note"), a commit that holds only this file, separate from the builder's commit b968416 and after it. It is the file's only commit. Author and committer on 8807bef are identical to those on the builder's commit, so history shows the separate arrival but not who typed the file. Reservation line committed in 230328d, before the starting point. |

## Commands refused

- `git -C "C:/Users/Harsh/Desktop/myproject/astro-tracker" status` - needed for checks 4 and 5
- `git -C "C:/Users/Harsh/Desktop/myproject/astro-tracker" log --format="%H %an <%ae> %ad %s" --date=iso -n 15` - needed for checks 4 and 5

Both were refused by the guard: "the verifier may run only the commands in docs/workflow/verifier-commands.txt and read-only git." The evidence above comes from commands inside the permitted set, each run alone from the project folder: `node --test examples/toy-chunk/slugify.test.js`, `git status`, `git status --ignored`, `git log --stat -n 8`, `git log --format=fuller -n 4`, `git diff 726bf7d HEAD --stat`, `git log --all --stat -- examples/toy-chunk/owner-note.txt`, `git log --stat 726bf7d..HEAD -- examples/toy-chunk/slugify.test.js`, `git show 8807bef`, `git show b968416`, `git show --stat 98f9753`. Nothing needed for a check was left unobtained.
