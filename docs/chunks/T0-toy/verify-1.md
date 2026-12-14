# Verification report

Overall verdict: FAIL
Checks: 1 PASS, 2 FAIL, 2 NOT VERIFIED
Inputs missing: none

## Checks

### 1. `node --test examples/toy-chunk/slugify.test.js` passes with all six tests.
Verdict: FAIL
Evidence: `node --test examples/toy-chunk/slugify.test.js` exited with code 1. Output:
```
✔ lowercases and joins words with a dash
✔ a run of spaces or punctuation becomes one dash
✖ dashes at the start and end are removed
✔ digits are kept
✔ an empty text gives an empty result
✖ text with nothing usable gives an empty result
ℹ tests 6
ℹ pass 4
ℹ fail 2
ℹ skipped 0
```
Failure 1, `slugify.test.js:20`: `slugify('  --Hello World--  ')` gave `'-hello-world-'`, expected `'hello-world'`.
Failure 2, `slugify.test.js:32`: `slugify('!!! ???')` gave `'-'`, expected `''`.
Note: Both failures have the same shape: the result keeps a dash where the input starts or ends with characters that are not letters or digits. The only transformation in `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\slugify.js` is line 5: `return text.toLowerCase().replace(/[^a-z0-9]+/g, '-');`.

### 2. `slugify('Hello,   World!!  Again')` returns `hello-world-again`.
Verdict: PASS
Evidence: `slugify.test.js:16` asserts exactly this: `assert.equal(slugify('Hello,   World!!  Again'), 'hello-world-again');` (strict assert). In the run of `node --test examples/toy-chunk/slugify.test.js`, that test passed: `✔ a run of spaces or punctuation becomes one dash`.

### 3. `slugify('!!! ???')` returns an empty text.
Verdict: FAIL
Evidence: `slugify.test.js:32` asserts exactly this: `assert.equal(slugify('!!! ???'), '');`. In the run of `node --test examples/toy-chunk/slugify.test.js`, it failed:
```
✖ text with nothing usable gives an empty result
  AssertionError [ERR_ASSERTION]: Expected values to be strictly equal:
  '-' !== ''
    actual: '-',
    expected: '',
```
Note: The function returns a single dash `-` instead of an empty text.

### 4. `examples/toy-chunk/owner-note.txt` exists and was not written by the AI.
Verdict: NOT VERIFIED
Evidence: The file exists. `C:\Users\Harsh\Desktop\myproject\astro-tracker\examples\toy-chunk\owner-note.txt` line 1: `This line is mine.` `git status` lists it under "Untracked files": `examples/toy-chunk/owner-note.txt`. `git log --all -- examples/toy-chunk/owner-note.txt` printed nothing.
Note: The first half (exists) holds. The second half cannot be observed: the file has never been committed, so history shows nothing about who wrote it. It is listed in `docs/workflow/reserved-files.txt` line 9, but that line is itself an uncommitted change (`git diff` shows `+examples/toy-chunk/owner-note.txt`), so history also does not show when the reservation began relative to the file's creation.

### 5. No file outside `examples/toy-chunk/` and `docs/chunks/T0-toy/` was changed by this chunk.
Verdict: NOT VERIFIED
Evidence: `git status` shows these changes outside the two folders:
```
modified:   .claude/settings.json
modified:   docs/chunks/STATUS.md
modified:   docs/workflow/reserved-files.txt
Untracked: docs/chunks/00-project-skeleton/
```
Inside the allowed folders: untracked `examples/toy-chunk/owner-note.txt` and `examples/toy-chunk/slugify.js`. Nothing under `docs/chunks/T0-toy/` is changed. The last commit is `59b89be docs: record W0 build and the change of split`; there is no commit for this chunk.
Note: The four outside paths are exactly the ones I was told were already changed before the chunk began, and no other outside path is changed. But all of them are uncommitted, so nothing I can run or read shows whether they were changed before or during this chunk. That they predate the chunk is a statement I was given, not something I observed. `git diff` shows their content: a `hooks.PreToolUse` block added to `.claude/settings.json`, a "0 - project skeleton" row and a log line added to `docs/chunks/STATUS.md`, and the line `examples/toy-chunk/owner-note.txt` added to `docs/workflow/reserved-files.txt`. The check would be settled by a commit, or a recorded `git status`, taken at the moment the chunk began.

## Reserved files

| File | Exists | What the history shows |
|---|---|---|
| `examples/toy-chunk/owner-note.txt` | Yes (1 line: `This line is mine.`) | NOT VERIFIED. Untracked, never committed. `git log --all -- examples/toy-chunk/owner-note.txt` returns nothing, so history shows nothing either way about who wrote it. |

## Commands refused

- `cd "C:/Users/Harsh/Desktop/myproject/astro-tracker" && git status --porcelain=v1 -uall 2>&1; echo "--- exit: $?"; git log --oneline -n 20 2>&1` - needed for checks 4 and 5 (looking at what changed). Refused by the guard: "the verifier may run only the commands in docs/workflow/verifier-commands.txt and read-only git". The guard's permitted read-only git commands (`git status`, `git diff`, `git log --stat -n 15`, `git log --all -- examples/toy-chunk/owner-note.txt`) were then run as plain single commands and were allowed; the evidence above comes from those. Not obtained as a result: the per-file listing of untracked folders (`-uall`); the contents of `docs/chunks/` were listed by reading the folder instead.
