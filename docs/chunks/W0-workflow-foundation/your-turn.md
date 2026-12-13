# Chunk W0 - Your turn

Two files are yours to write.
I will not edit either of them, and I will not show you a finished version.
When you want help, ask: I answer with a question first, then a hint, then a pointer, and only then a small example on different data.

Bootstrap note: the guard does not exist until you write it, so in this chunk your two files are protected by this instruction, not by the hook.

## Before you start

Done on 13 Dec 2026: the repository exists on a branch named `main`, and commits carry your GitHub "noreply" address.
Nothing is committed yet.

## Part 1 - `.claude/hooks/guard-rules.js`

### What it is

One pure function that decides whether an AI tool call is allowed.
It reads no files and touches nothing outside its arguments.
That is what makes it easy to test.

### The contract

```js
'use strict';

/**
 * @param {object} input   the tool call, exactly as the app describes it
 * @param {object} config  what the guard knows about this project
 * @returns {{allow: true} | {allow: false, reason: string}}
 */
function decide(input, config) {
  // yours
}

module.exports = { decide };
```

`input` looks like one of these:

```js
{ tool_name: 'Edit',         tool_input: { file_path: 'C:\\work\\demo\\src\\app\\Billing.js' } }
{ tool_name: 'NotebookEdit', tool_input: { notebook_path: 'C:\\work\\demo\\notes.ipynb' } }
{ tool_name: 'Bash',         tool_input: { command: 'git status' }, agent_type: 'chunk-verifier' }
```

`agent_type` is present only when a subagent made the call.

`config` looks like this:

```js
{
  projectDir: 'C:\\work\\demo',        // absolute
  platform: 'win32',                    // or 'linux', 'darwin'
  reserved: ['src/app/Billing.js', 'src/owner/'],   // null when the list file could not be read
  verifierCommands: ['node --test tests/all.test.js'], // null when that file could not be read
  ownPaths: ['.claude/hooks/', '.claude/settings.json', ...],
  verifierAgent: 'chunk-verifier',
}
```

### The rules, in plain words

The 44 tests in `guard-rules.test.js` are the exact contract.
This is the same thing in prose.

1. A tool that neither edits files nor runs commands is always allowed.
   - Edit tools: `Edit`, `Write`, `MultiEdit`, `NotebookEdit`.
   - Shell tools: `Bash`, `PowerShell`, `Monitor`.
2. If either list is `null`, refuse, and name the file that needs fixing.
3. For an edit tool:
   - the verifier is always refused;
   - a call with no path is refused;
   - a path outside the project is allowed;
   - a path matching one of `ownPaths` is refused;
   - a path matching one of `reserved` is refused, and the reason names the entry as written in the list;
   - anything else is allowed.
4. An entry ending in `/` covers everything inside that folder. Any other entry is one exact file.
5. For a shell tool, when the caller is the verifier: allow only a command that equals a line in `verifierCommands` (ignoring spaces at the ends), or a read-only `git status`, `git diff`, `git log` or `git show` made of plain arguments. Refuse everything else.
6. For a shell tool, when the caller is anyone else: refuse a command that names a reserved entry. Allow the rest.
7. The verifier is the agent whose type equals `verifierAgent`, or ends with `:` followed by it (that is how it is named once shipped in a plugin).

### Things that will bite, left for you to work out

- The app sends absolute paths. On Windows they come with backslashes. The lists use forward slashes.
- Windows ignores letter case in file names. Linux does not.
- A path can contain `..`.
- `src/owner/` must not match `src/owner-notes/`, and `Billing.js` must not match `Billing.jsx`.
- "A read-only git command made of plain arguments" has to shut out `;`, `&&`, `|`, `>`, `$( )`, and one git option that writes a file. The tests name it.

Node's built-in `path` module has a Windows flavour and a POSIX flavour you can choose between, whatever machine the code runs on.
That is the only pointer I will give up front.

### Run the tests

```
node --test .claude/hooks/guard-rules.test.js
```

Before you write anything, every test fails, because the file does not exist.
You are done when it reports 44 passed.
I ran the tests against a private version of my own to be sure they can all pass together; that version is not in the project.

## Part 2 - `.claude/agents/chunk-verifier.md`

### What it is

The instructions for the independent agent that checks each chunk.
You wrote `redesign-tester` for your own plugin; this one is stricter and must work for any project.

### What the file must have

At the top, between `---` lines:

- `name: chunk-verifier` (the guard recognises it by this name);
- a `description` saying when it is used;
- `tools: Read, Grep, Glob, Bash` as an allow-list, with no other tool.

A misspelled field name is silently ignored and gives no protection, so check each one against the documentation: https://code.claude.com/docs/en/sub-agents.md

In the body, in your own words:

1. **Its role.** It tests and reports. It never fixes, never edits, never suggests it could.
2. **What it is given.** The acceptance checks, what changed, the profile, the reserved-files list, and on later rounds the previous report. Nothing about how the work was built.
3. **How it works.** Each check is tested by running something or reading something, never by reasoning that it "should" work.
4. **Its verdict for each check.** PASS, FAIL or NOT VERIFIED, each with evidence: the command and the relevant output, or the file and line.
5. **Its overall verdict.** PASS only when every check is PASS. NOT VERIFIED is never a pass.
6. **When a command is refused.** It reports the check as NOT VERIFIED and says which command it needed. It does not look for another way.
7. **Who wrote the reserved files.** It checks, as far as the history can show, that the files on the reserved list were not written by the AI.
8. **The shape of its report.** One fixed layout, because the loop saves it word for word.

It must contain none of the project words listed in `docs/workflow/profile.md`.

### Questions to think about while writing

- A test passes. Is that enough to mark the check PASS? When is it not?
- What should it do if an acceptance check is too vague to test?
- You told `redesign-tester` "You test; you never fix". What else might an agent do that weakens an independent verdict, short of fixing?

## Part 3 - Switching the guard on

We do this together, after parts 1 and 2 are done and the 44 tests pass.
Not before: a guard switched on without its rules file blocks every edit, which is exactly what it is designed to do.

You will paste a `hooks` block into `.claude/settings.json`.
From that moment I cannot edit that file, the two lists, or anything in `.claude/hooks/`.
Then we run the toy chunk in `docs/chunks/T0-toy/` to watch every guard work for real.

## Help given

To be filled in as we go: which rung of the ladder was needed, and for what.
