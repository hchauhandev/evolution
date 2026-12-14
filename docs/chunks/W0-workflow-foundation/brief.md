# Chunk W0 - The workflow's foundation - Brief

Started 13 Dec 2026.
Lane: full loop.
Step 1 (Brief) passed on 13 Dec 2026.
The design questions were handed to the AI (see `answers.md`), and you agreed the design, the split and the acceptance checks.
Step 2 (Your turn) was dropped for this chunk on 14 Dec 2026 at your request: the AI wrote the two files first given to you, and you review them.
The reason and what is left are in `your-turn.md`.
The chunk is now at step 4 (Verify), waiting for the guard to be switched on.

## Goal

The smallest working version of the workflow, proven on a throwaway example before any product code.

## Recall check

None.
This is the first chunk, so there are no earlier notes to recall from.

## Concept: five building blocks, five different jobs

You have already used two of these in your `fusion-redesign` plugin (skills and an agent).
The other three are what make this workflow trustworthy.
A Spring comparison is given for each, because you will meet the Spring versions in later chunks.

| Building block | What it is | When it loads | Can it force behaviour? | Spring comparison |
|---|---|---|---|---|
| Project instruction file (`CLAUDE.md`) | Short notes about the project | Every conversation, always | No. It is a request the AI usually follows. | `application.properties`: read at every start, sets defaults |
| Skill | A written procedure in a `SKILL.md` file | Only its one-line description is always present. The body loads when the skill is used. | No. It is a request too. | A lazily loaded bean: nothing is created until something needs it |
| Subagent | A helper with its own fresh conversation and its own tool limits | Only when launched. Only its final report comes back. | Partly. Its tool list is enforced by the app, not by its instructions. | A call to a separate service: you send a request, get a response, and share no memory |
| Hook | A script the app runs at fixed moments, such as before a file edit | Every time its moment occurs | Yes. It can block the action. | A servlet filter: it sees every request before the controller and can reject it |
| Permission rule | An allow or deny line in the settings file | Always in force | Yes. A deny rule holds in every mode. | A security rule that denies a URL pattern |

The one idea to take from this table: **instructions ask, hooks and rules enforce.**
The official guidance says the same in one sentence: if something has to happen every time, make it a hook.

Two facts about cost, because they shape the design:

- Everything in the instruction file is paid for in every single request. A study of such files found that longer ones lowered task success and raised cost. So ours stays short.
- A skill costs almost nothing until it is used. So detail belongs in skills, split into small files that load only when needed.

What I checked on this machine for the hook script:

| Tool | Present | Note |
|---|---|---|
| Git Bash | yes, 5.2 | The app runs hook commands in it by default on Windows |
| Python | yes, 3.13 | |
| Node | yes, 24 | |
| `jq` | no | The official hook examples use it to read the hook's input |
| Project `.claude` folder | not yet | Created in this chunk |
| Git repository | not yet | You create it in this chunk |

Your existing setup has one hook already: a beep on notifications, written for PowerShell.

## Design questions

Answer these before I show my design.
Short answers are fine, and "I don't know, but my guess is..." is a good answer.
You can answer in chat by voice; I will save your words unchanged in `answers.md` next to this file.

**Q1. Keeping the verifier read-only.**
In your `fusion-redesign` tester you wrote `disallowedTools: Edit, Write, NotebookEdit`.
The verifier here must also be unable to change any file.
But it has to run the tests to check them, and running commands needs the Bash tool.
What route could an agent with Bash still use to change a file, and how would you close it?

**Q2. When the guard itself breaks.**
The reserved-files hook reads a list of paths and blocks the AI from editing them.
Suppose the list file is missing, or the hook script crashes with an error.
Should the edit be allowed or blocked in that case, and why?

**Q3. What the verifier is told.**
The verifier starts with a fresh conversation and knows only what we hand it.
List what it should be given.
Then name one thing it should deliberately not be given, and say why.

**Q4. One skill or six.**
The loop has six steps.
We could write six separate skills, one per step, or one skill with six small reference files.
Which would you choose, and what is the cost of the other option?

**Q5. Resuming after a break.**
Tomorrow you open a new conversation that remembers nothing of today.
What must be written down, and where, so the AI can tell exactly which chunk and step we are on and what is waiting on you?
Your `fusion-redesign` plan file already solves a version of this.

**Q6. Language for the hook script.**
The hook runs on every file edit, must work on Windows now, and should work on other people's machines if the workflow is published later.
`jq` is not installed here. Bash, Python and Node are.
Which language would you write it in, and what is the trade-off?

## Design

Decided by the AI on 13 Dec 2026, by your two goals: the application first, a workflow other developers can use second.
Every choice below was checked against the current Claude Code documentation the same day.
Where the documentation was silent, it says so.

### What the documentation check changed

Five facts shaped the design more than anything else.

1. **A hook fails open.** If the hook script crashes, takes too long, or its language is not installed, the edit goes through. Blocking on failure has to be designed in.
2. **There is no command sandbox on Windows.** An agent that may run commands cannot be technically stopped from writing a file through one. It can only be limited to known commands and checked afterwards.
3. **Hooks set in the project's settings also run inside subagents.** The hook is told which agent is calling. So one guard script can serve both jobs.
4. **A subagent's permission setting is ignored** when the main session runs in an automatic mode, which is how this session runs. So the design does not rely on it.
5. **A misspelled field in an agent file is silently ignored.** A typo gives no protection and no error. So every protection is proven by a test, never assumed.

### Q1 - Keeping the verifier read-only

The routes a command-running agent has to change a file: redirecting output into it, commands that copy, move or delete, `git` commands that rewrite files, and a script that writes.
Three layers close them.

- **An allow-list of tools, not a deny-list.** The verifier gets `Read`, `Grep`, `Glob` and `Bash`, and nothing else. A deny-list like the one in your `fusion-redesign` tester has to name every writing tool, and misses new ones. An allow-list misses nothing.
- **Only known commands.** For the verifier, the guard allows a command only if it exactly matches a line in `verifier-commands.txt` (the project's own check commands), or is one of a short fixed list of read-only `git` commands. Exact matching needs no clever parsing, so there is little to get wrong.
- **Check afterwards.** The loop records `git status` before and after the verifier runs. If any tracked file changed, the verdict is thrown away and you are told.

Honest limit: the test command itself runs the project's code, and a test can write a file.
The third layer is what catches that.

### Q2 - When the guard itself breaks

**Blocked.**
A guard that lets everything through when it is broken is worse than no guard, because you believe you are protected.

- Inside a project that uses the workflow, a missing list file, an unreadable list or a script error all block the edit, with a message saying what to fix.
- In a project that does not use the workflow, the guard does nothing. This matters once it is published, so it cannot freeze someone's unrelated project.
- The hook is also marked to block when it fails to start at all. That setting needs Claude Code 2.1.295 or newer, and this machine's command-line version is 2.1.281. The acceptance checks show how it really behaves here, and updating Claude Code is on your list below.

### Q3 - What the verifier is told

Given:

- the chunk's acceptance checks;
- which commits or files changed;
- the project profile (how to run the checks);
- the reserved-files list, to confirm you wrote those files;
- on a second round, the previous round's list of failures.

Deliberately not given: the builder's conversation and the builder's own account of what works.
An agent handed a claim tends to return it confirmed.

Each check comes back as PASS, FAIL or NOT VERIFIED, with evidence: the command and its output, or the file and line.
The overall verdict is PASS only if every check passed.
NOT VERIFIED never counts as a pass.
The verifier cannot write files, so its report is saved word for word into `verify-N.md` by the loop.

### Q4 - One skill or six

**One skill, `chunk`, with one small reference file per step.**

- Only one line of description is always in context, instead of six.
- The steps cannot be run out of order, because one file owns the order.
- The shared rules are written once.

The cost of six separate skills would be six descriptions in every request, rules copied six times, and nothing stopping step 4 from running before step 2.

### Q5 - Resuming after a break

Two places, one rule.

- `docs/chunks/STATUS.md` says **where** we are: one row per chunk with its lane, step, gate, who it is waiting on and for what, verifier rounds, and last commit.
- The chunk's own folder says **what** happened: brief, answers, verify reports, explain-back.
- The rule: the status row changes in the same commit as the step's file, so the two can never disagree.

The project instruction file carries one line pointing at `STATUS.md`, so a new conversation finds it without being told.

### Q6 - Language for the hook script

**Node, as one file with no installed packages.**

| Option | Verdict |
|---|---|
| Bash with `jq` | No. It needs Git Bash on Windows, which Claude Code does not require, and `jq`, which is not installed here. |
| Python | No. The command is `python` on some machines and `python3` on others, and Windows ships a fake `python` that opens the store. |
| PowerShell | No. It is not normally present on macOS or Linux. |
| Node | Yes. One command name on every system, reads the hook's input without extra tools, and handles Windows paths. |

The trade-off: nothing is guaranteed to be installed on every developer's machine, Node included.
The published version will state Node 18 or newer as a requirement, and a missing Node blocks with a clear message, not silently.
A bonus for this project: plain JavaScript is already your front-end language, so the guard is practice for it.

### Who owns the guard's own files

The guard would be pointless if the AI could edit the list it enforces.
So these files are yours only, and the guard refuses AI edits to them:

- `docs/workflow/reserved-files.txt`
- `docs/workflow/verifier-commands.txt`
- `.claude/hooks/` (the guard itself)
- `.claude/settings.json`
- `.claude/agents/chunk-verifier.md` (added while building: an AI that could rewrite the verifier's instructions could weaken its own check)

In each brief I propose the reserved files, and you paste those lines into the list yourself.
That is a ten-second step, and it means the lock is in your hands.

### Files this chunk creates

```
.claude/
  settings.json                 hook registration, secrets deny rules
  skills/chunk/
    SKILL.md                    the loop, short
    steps/1-brief.md ... 6-improve.md
  agents/chunk-verifier.md      the read-only verifier
  hooks/
    guard.js                    reads the hook's input, calls the rules, answers
    guard-rules.js              the decision itself, as a pure function
    guard-rules.test.js         its tests
docs/
  workflow/
    profile.md                  this project's commands and standards
    reserved-files.txt          yours
    verifier-commands.txt       yours
    generic-pieces.txt          which files are generic, for the "no project words" check
    repeat-log.md               tasks done by hand, counted toward the rule of three
  chunks/
    STATUS.md
    W0-workflow-foundation/     this folder
examples/
  toy-chunk/                    a tiny throwaway chunk for the end-to-end run
CLAUDE.md                       a few lines, pointing at STATUS.md
.gitignore                      keeps HANDOFF-full.md and secrets out
```

### Honest limits of this design

- The reserved-files guard stops the edit tools completely. For shell commands it refuses any command that names a reserved file, which catches accidents but is not a wall, because Windows has no sandbox.
- The guard depends on Node being installed.
- None of this is proven until the acceptance checks have run on this machine.

## Split: who writes what

| File | Who | Why |
|---|---|---|
| `guard-rules.test.js` | AI, first | The tests are the contract. You get them before you write a line. |
| `guard-rules.js` | AI (first planned as yours) | Changed on 14 Dec 2026. You read it; you did not write it. |
| `agents/chunk-verifier.md` | AI (first planned as yours) | Changed on 14 Dec 2026. You read it; you did not write it. |
| `guard.js` (input and output wrapper) | AI | Plumbing. |
| `chunk` skill and its six step files | AI | |
| `STATUS.md`, `profile.md`, `CLAUDE.md`, `.gitignore`, `settings.json` | AI | You then take ownership of `settings.json`. |
| `examples/toy-chunk/` | AI | |

Only you can do:

- Run `git init` in this folder, and tell me which email your commits should carry. The repository becomes public in chunk 0, so GitHub's private "noreply" address is the safe choice.
- Update Claude Code to 2.1.295 or newer, so the block-on-failure setting works.
- Paste the reserved lines into `reserved-files.txt` when the step starts.

Why the split changed: the two files are workflow plumbing in JavaScript and Markdown.
Your stated priority is the application first and the workflow second, and your own writing time belongs on the application's Java.
So from here on, "Your turn" applies to the application's code, and workflow pieces are written by the AI and read by you.

What this costs, stated plainly: no file in W0 was written by you, so acceptance check 16 ("all six steps") is met with step 2 recorded as dropped, not as done.

## Acceptance checks

The independent verifier will test exactly this list.

1. Running the `chunk` skill with no arguments reports the current chunk and step from the status file.
2. With a path on the reserved list, an AI attempt to edit that file is refused, and the refusal message names the file.
3. With the reserved list empty, the same edit succeeds.
4. With the reserved list missing or unreadable, the edit is refused with a message saying what to fix.
5. With the guard script made to crash on purpose, the edit is refused. If this machine's Claude Code version lets it through, that is recorded as a known limit with the version needed.
6. An AI edit to the guard's own files (the two lists, `.claude/hooks/`, `.claude/settings.json`) is refused.
7. In a folder that does not use the workflow, the guard allows edits.
8. The verifier has no edit tool. A shell command outside its allowed list is refused.
9. After a verifier run, no tracked file has changed.
10. Given a deliberately broken toy change, the verifier returns FAIL and names the broken check with evidence.
11. Given the fixed toy change, the verifier returns PASS.
12. A check the verifier cannot run is reported as NOT VERIFIED, and the overall verdict is not PASS.
13. A read of a secrets file such as `.env` is refused.
14. The guard's unit tests pass.
15. The files listed in `generic-pieces.txt` contain no project-specific words (Java, Spring, star, theme, tracker).
16. One toy chunk has run through all six steps, and each step left its file in the toy chunk's folder.

## Sources

- Skills: https://code.claude.com/docs/en/skills.md
- Subagents: https://code.claude.com/docs/en/sub-agents.md
- Hooks: https://code.claude.com/docs/en/hooks-guide.md
- Permissions: https://code.claude.com/docs/en/permissions.md
- Hook reference, including failure behaviour: https://code.claude.com/docs/en/hooks
- Sandboxing and platform support: https://code.claude.com/docs/en/sandboxing , https://code.claude.com/docs/en/setup
- Best practices: https://code.claude.com/docs/en/best-practices
- Study on instruction files: https://arxiv.org/abs/2602.11988
