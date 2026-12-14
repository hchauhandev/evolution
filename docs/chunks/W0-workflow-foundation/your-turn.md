# Chunk W0 - Your turn

## What changed

This step first gave you two files to write: `.claude/hooks/guard-rules.js` and `.claude/agents/chunk-verifier.md`.
On 14 Dec 2026 you asked the AI to write them, so the work on the application can begin.
Your words are in `answers.md`.

Both files are now written by the AI.

| File | State |
|---|---|
| `.claude/hooks/guard-rules.js` | Written. The 44 tests in `guard-rules.test.js` pass. |
| `.claude/agents/chunk-verifier.md` | Written. It has not run yet: a new agent file is only picked up by a new conversation. |

## What you do instead: read them

Reading both takes about ten minutes.
Three things worth noticing, because the same ideas come back in the application:

- `guard-rules.js` is a pure function: it reads no file and no setting, so every rule has a test. The plan engine in chunk 7 is built the same way, for the same reason.
- A list that cannot be read is treated differently from an empty list. "Nothing is reserved" allows the edit; "cannot tell" blocks it.
- The verifier is given an allow-list of tools and exact commands, not a deny-list. Spring Security's rules in chunk 4 follow the same thinking: deny by default, allow by name.

## Checked without the app, on 14 Dec 2026

The guard script was run directly, with a sample tool call fed in each time.

| Sample call | Result |
|---|---|
| Edit to an ordinary file | allowed |
| Edit to `.claude/settings.json`, to a file in `.claude/hooks/`, to `reserved-files.txt`, to the verifier's file | refused, each message names the entry |
| Any edit made by the verifier | refused |
| Verifier runs a listed command | allowed |
| Verifier runs `npm install` | refused, and told to report NOT VERIFIED |
| Input that is not valid JSON | refused |
| A folder with no workflow profile | allowed |

A read of `.env` through the app was refused by the permission rule.

This shows the script is right.
It does not show that the app calls the script, which is what the toy run is for.

## What is left, and only you can do it

Three small actions switch the guard on and set up the toy run.
Each is one command in PowerShell, run from the project folder.

1. Switch the guard on. This copies a prepared settings file, with the hook added, over the current one:

   ```powershell
   Copy-Item docs/chunks/W0-workflow-foundation/settings-with-guard.json .claude/settings.json
   ```

2. Create the toy chunk's reserved file, with any line of your own:

   ```powershell
   Set-Content examples/toy-chunk/owner-note.txt "This line is mine."
   ```

3. Reserve it:

   ```powershell
   Add-Content docs/workflow/reserved-files.txt "examples/toy-chunk/owner-note.txt"
   ```

Then open a new conversation in this project and say "continue".
A new conversation is needed because the app reads hooks and agent files when it starts.

From the moment step 1 is done, the AI cannot edit `.claude/settings.json`, the two list files, anything in `.claude/hooks/`, or the verifier's file.
A change to any of them is given to you as text to paste.

## The toy run, about ten minutes

It follows `docs/chunks/T0-toy/brief.md`.

1. The AI tries to edit `owner-note.txt`. The guard must refuse.
2. The AI writes `slugify.js` with one deliberate mistake.
3. The verifier must return FAIL and name the broken check.
4. The AI fixes it, and the verifier must return PASS.
5. You answer one explain-back question.

The 16 acceptance checks in `brief.md` are run in that session, and each result is recorded, including any that fail.

## Optional

Update Claude Code to 2.1.295 or newer.
The settings file can then also block when the guard script fails to start at all (for example, if Node is removed).
Until then that one case lets the edit through, and acceptance check 5 records what really happens on this machine.

## Help given

None was needed: the step was dropped before you started writing.
