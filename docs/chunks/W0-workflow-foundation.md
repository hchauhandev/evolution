# Chunk W0 - Workflow foundation

Closed 14 Dec 2026.
Shortened to this one note on 16 Dec 2026.

## What was built

- The `chunk` skill, which runs each chunk through its steps.
- The guard: a hook that refuses AI edits to reserved files and to its own files, and limits the verifier to a fixed list of commands. 44 unit tests.
- The verifier: a separate read-only agent that is told nothing about how the work was built.
- A permission rule that refuses reads of secret files.
- The workflow's own private repository, `xlr8`, filled by one sync script.

A toy chunk, `tools/toy-chunk/`, was used to try it all on something tiny.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| The guard blocks when it is broken or cannot read its lists | A guard that lets everything through when broken makes you believe you are protected | A broken list stops work until it is fixed |
| The guard does nothing in a project with no `profile.md` | It must not freeze an unrelated project | None |
| The verifier has a list of allowed tools and commands, not a list of forbidden ones | A list of forbidden things always misses something | Each new command has to be added by the developer |
| The guard's own files can only be edited by the developer | Otherwise the AI could switch it off | The developer pastes those lines by hand |
| The guard is written in Node with no packages | One command name on every system | Node has to be installed |
| One skill with one file per step, not one skill per step | Rules are written once, and steps cannot run out of order | None |
| The developer writes application code only; the AI writes the workflow's tooling | His time belongs on the application | He reads the tooling but does not practise writing it |

## Result

13 of 16 acceptance checks were met.
The toy run had three verifier rounds and never got one clean PASS: first a deliberate bug, then an uncommitted file, then unrelated commits inside its range.
That led to the rule that a chunk starts from a commit.

## Not checked

- Whether the guard blocks when Node cannot start at all.
- Whether the guard stays out of the way in another project, run live. A run by hand says yes.
