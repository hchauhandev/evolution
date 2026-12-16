# XLR8 - the AI workflow

Drafted 13 Dec 2026.
Status: draft, waiting for Harsh's review.
XLR8 is the name you chose on 13 Dec 2026.
A proper name check (existing projects and trademarks) is done before it is published, not now.

This file describes how AI is used to build Evolution.
`docs/plan/PLAN.md` describes what gets built.
The workflow is designed from day one to be lifted out into its own GitHub project that other people can use on any stack.

## 1. Why this workflow is different

Published agent workflows (Spec Kit, BMAD, superpowers, Compound Engineering and others) all aim at the same thing: better output from the agent.
Their human checkpoints are approvals of documents.
None of the prominent ones checks that the developer understands what was built.

Research says that gap matters:

- In a controlled study, developers who delegated to AI scored 50% on a later quiz against 67% for those who did not, with the widest gap on debugging.
- The same study found the people who learned well used AI differently: they asked conceptual questions, or generated code and then worked to understand it.
- A study of about 1,000 students found unguarded AI help raised practice scores and lowered exam scores, while a guard-railed tutor did not lower them.
- Being asked to explain each step before the code is revealed gave the best match between how much people thought they knew and how much they did.

XLR8 aims at two results at once: production-quality code, and a developer who can explain every part of it.
Its gates are passed with evidence of understanding, not with "looks good".

Your own `fusion-redesign` plugin sits at the opposite end: fully autonomous, with a tester's verdict as the only gate.
This workflow reuses what that plugin proved (an independent tester, the plan as the tester's contract, a status table for resuming) and adds the human as a required participant.

## 2. Principles

1. **Gates need an artifact.** A gate is passed by a written answer, your own committed code, or a test run. Never by a yes.
2. **Predict, then reveal.** The AI asks the design question before showing its design.
3. **You write first.** Files reserved for you cannot be edited by the AI. A hook enforces this; an instruction would leak.
4. **The builder never grades its own work.** A separate read-only agent with fresh context checks each chunk.
5. **Enforce with hooks, ask with instructions.** Anything that must happen every time is a hook or a permission rule. The set of hooks stays small.
6. **Tests are the contract.** "Done" means the acceptance checks pass, on your machine and in the automated run.
7. **Facts come from documentation, not from memory.** Versions, limits and library behaviour are checked before use.
8. **Small instruction files.** The project instruction file stays under about 60 lines. Detail lives in skills and loads only when needed.
9. **Ceremony matches size.** Small work takes a fast lane, so the full loop is never rubber-stamped.
10. **Skills are extracted, not invented.** A skill is created when a task has repeated, and every skill ships with tests of its own.
11. **Fading.** As you master a concept, your share of the writing grows and the AI's shrinks.
12. **Nothing is hidden.** Every step leaves a file you can read, so you always know what the AI did and why.

## 3. The loop

Every chunk in `docs/plan/PLAN.md` runs through six steps.

```
Brief -> Your turn -> Build -> Verify -> Record -> Improve
  |          |           |         |          |          |
 gate       gate       guards     gate      files     workflow
(answers) (your code)  (hooks)  (verdict +           gets better
                                 explain-back)
```

### Step 1 - Brief

- **Recall first.** Two or three short questions drawn from earlier chunks' learning notes. Bringing knowledge back from memory is what makes it stick.
- **Concept.** The AI explains the chunk's topic in plain words and ties it to your course material.
- **Design questions.** The AI asks them before showing its own design. You answer in writing.
- **Design.** Then the AI shows its design, a diagram where it helps, and the list of files.
- **Split.** Which files are yours to write and which are the AI's.
- **Acceptance checks.** The "done when" list, written so an independent agent can test it.
- **File:** `docs/chunks/NN-name/brief.md`, with your answers in `answers.md`.
- **Gate:** your written answers exist and you have agreed the acceptance checks.

### Step 2 - Your turn

- The files reserved for you are listed in one file. A hook blocks the AI from editing anything on that list.
- You write the code and its tests.
- When you ask for review, the AI responds on a ladder: first a question, then a hint, then a pointer to the right place, and only last an example. It does not rewrite your code.
- **Gate:** your code is committed by you and its tests pass. The reserved list is then cleared.

### Step 3 - Build

- The AI writes the remaining code in small commits, tests first where there is logic.
- A hook formats each file after it is edited.
- Any new library or tool is checked against its documentation first.
- A design pattern is added only when the problem it solves is visible in the code.
- If something unplanned appears, the AI stops and asks.

### Step 4 - Verify

Three separate checks, because each catches what the others miss.

- **Machine.** The full automated check passes: formatting, tests, coverage, architecture rules, static analysis.
- **Independent agent.** A read-only agent that has not seen the build conversation tests the chunk against the acceptance checks and returns PASS or FAIL with evidence. A FAIL goes back to Build. Three FAILs on one chunk stop the loop and bring the problem to you.
- **You.** You run the demo yourself, then answer an explain-back: two or three questions, one of which is always a debugging exercise on the new code.
- **Files:** `verify-N.md` for each round, and `explain-back.md` in your words.
- **Gate:** PASS from the agent, and your explain-back written.

### Step 5 - Record

- A decision record for each real decision made in the chunk.
- An entry in the patterns file for each pattern used.
- Updated diagrams.
- Your learning notes: what the chunk taught you, and one sentence for an interview.
- Recall questions for future briefs are taken from these notes.

### Step 6 - Improve

A short retro on the workflow itself.

- What did we do by hand for the second or third time?
- Where did the AI go wrong, and which missing instruction or check allowed it?
- Which instruction or skill did nothing useful and can be deleted?
- **Outcome:** at most one improvement per chunk: a new skill, a sharper skill, a new hook, or a deletion.

### Fast lane

For a small fix or a tiny change: a five-line brief, no "your turn", machine check and a quick independent check, one line in the record.
The chunk's size decides the lane, and the brief says which lane it is.

## 4. The building blocks

Claude Code offers several ways to shape how the AI works.
Each has a different job, and using the right one is itself part of what you learn.

| Building block | What it is | Its job here |
|---|---|---|
| Project instruction file (`CLAUDE.md`) | Short notes loaded into every conversation | Project facts and the few conventions that always apply |
| Skill | A written procedure that loads only when needed | Each repeatable procedure: the loop, and tasks that repeat |
| Subagent | A helper with its own fresh context and its own tool limits | The independent verifier; research that would clutter the main conversation |
| Hook | A script the app runs automatically at fixed moments | Guarantees: reserved files, formatting, later the commit and test checks |
| Permission rule | An allow or deny rule in settings | Secrets can never be read or committed |
| Plugin | A package of skills, agents and hooks | How the workflow is shared and installed |
| Eval suite | Test cases for a skill, run with and without it | Proof that a skill makes things better, not just longer |

### What exists on day one (built in chunk W0)

Deliberately small.

| Piece | Kind | Purpose |
|---|---|---|
| `chunk` | Skill | Runs the six-step loop. One short main file; each step's detail sits in its own reference file and loads only for that step. |
| `chunk-verifier` | Subagent, read-only | The independent check in step 4. It cannot edit files. |
| Reserved-files guard | Hook | Blocks AI edits to the files reserved for you. |
| Secrets rule | Permission rule | Denies reading secret files. |
| `docs/chunks/STATUS.md` | State file | One row per chunk: step, gate, verifier rounds, commit. This is how work resumes after a break. |
| `docs/workflow/profile.md` | Project profile | The project-specific facts the generic workflow needs: build, test, format and run commands, and where the standards live. |

Added in chunk 1, once the tools exist: the format-after-edit hook.

### What gets added later, and only by the retro

Likely candidates, none built in advance:

| Candidate skill | Would be extracted when |
|---|---|
| New endpoint in house style | The third endpoint is written |
| New database migration | The third migration is written |
| New entity with repository and tests | The third entity is written |
| Add a theme | The second theme is added |
| New front-end module | The third screen section is written |
| Check a fact against documentation | The third library lookup |

**The extraction rule.** First time: done by hand, together, so you learn it. Second time: noted in `docs/workflow/repeat-log.md`. Third time: extracted into a skill with the `skill-creator` skill, with at least three test cases written before the skill's text.

## 5. Skills you already have, and where they are used

| Existing skill | Used for |
|---|---|
| `senior-technical-advisor`, `business-tech-debate` | Decisions that deserve a second opinion before a decision record is written |
| `engineering:architecture` | Writing decision records in step 5 |
| `engineering:system-design` | Briefs for design-heavy chunks (6, 7, 10, 12) |
| `engineering:testing-strategy` | The test plan inside a brief |
| `code-review`, `engineering:code-review`, `simplify` | Code-level review alongside the verifier in step 4 |
| `security-review` | Chunks 4, 6 and 14 |
| `engineering:debug` | When stuck, with one change: you state your diagnosis first |
| `neon`, `neon-postgres` | The production database in chunk 3 |
| `engineering:deploy-checklist` | Chunks 3 and 14 |
| `qa` (yours) | Full test pass before launch in chunk 14 |
| `engineering:documentation` | README and the runbook |
| `engineering:tech-debt` | A periodic clean-up review |
| `skill-creator` | Step 6, whenever a skill is created or changed |
| `case-study`, `portfolio`, `resume` (yours) | Turning the finished project into portfolio and resume material |
| `fusion-redesign` (yours) | Not used directly. It is the model for the verifier agent and the status table. |
| `start-ticket` (yours) | Not used directly. Its brief, plan stop, build, test, report shape is the ancestor of this loop. |

## 6. Keeping the workflow generic

The goal is a workflow that works for any project and any stack.
Three rules protect that from the first day.

1. **No project words in the workflow.** The `chunk` skill, the verifier and the hooks never mention Java, Spring, stars or themes. Anything project-specific is read from `docs/workflow/profile.md` or lives in a project skill.
2. **Two homes.** Generic pieces and project-specific skills are kept in separate folders, so lifting the generic part out is a move, not a rewrite.
3. **A retro check.** Each retro searches the generic pieces for project words and removes any that crept in.

## 7. From this project to its own GitHub project

The workflow is developed inside this repository for the whole build.
It is used from the first chunk and refined by every retro.
It is released as its own project only after the product is finished and you judge the workflow good enough.

Changed on 14 Dec 2026, at your request: the workflow also has its own repository from now on, named `xlr8`, private on GitHub.
It holds a clean copy of the generic pieces, and is updated as this project moves forward.
This repository stays the source of truth, because this is where the workflow is used.
One script in `xlr8` copies the pieces listed in `docs/workflow/generic-pieces.txt` across, and refuses to copy if any of them contains a project word.
The stages below still hold: making it public, the second-project test and the release all wait for the finished product.

| Stage | When | What happens | Proof it worked |
|---|---|---|---|
| W0 | Before chunk 0 | The day-one pieces are built and tried on a throwaway example | The loop runs end to end once |
| In use | Chunks 0 to 15 | The workflow runs every chunk and improves through the retros. Each extracted skill gets its own test cases at the time it is created. | The status file and retro log show it getting better |
| Decision | After the product is done | You decide whether the workflow is worth publishing | Your call |
| Extract | If yes | The generic pieces move to their own repository as a plugin, with a README, a loop diagram, a limitations section and an eval suite | This project installs it from that repository and keeps working |
| Second-project test | After extraction | The workflow is run on a small project in a different stack | It works with only a new profile file and no changes to the workflow |
| Release | After that test | Version 1.0, MIT licence, with this project's commit history as the worked example | A stranger can install it and run one chunk |

Why not publish earlier: a workflow extracted before it has survived a whole project captures guesses, not practice.
The cost of having the second repository early is one sync command after each chunk's retro.
The rules in section 6 make sure the later extraction is a move, not a rewrite.

## 8. What you learn about AI, chunk by chunk

| Chunk | AI topic |
|---|---|
| W0 | The building blocks: instruction file, skill, subagent, hook, permission rule. You write the verifier's instructions and the hook script yourself. |
| 0 | Project instructions: what belongs in them and why short beats long |
| 1 | Hooks as guarantees. Trying the built-in "Learning" output style and comparing it with our loop. The first retro. |
| 2 | Subagents and fresh context. Why an independent checker finds more. |
| 3 | Keeping secrets away from an agent: permission rules and safe boundaries |
| 4 | AI-assisted security review and threat listing |
| 5 | Prompt engineering for real: one prompt that must work on three different AI tools, tested with a fixed set of cases. This is your first eval set. |
| 6 | Writing an eval suite for a skill and reading its results against a baseline |
| 7 | AI as reviewer only. You drive, it questions. |
| 8 | An agent driving the browser to check a screen |
| 10 | Running agents in parallel and combining their results |
| 12 | Designing a multi-step agent procedure with a preview-and-confirm step |
| 14 | A full multi-agent test pass with your `qa` skill |
| After the product | Packaging, versioning, documenting and publishing an agent workflow |
| 18 (optional) | Building an MCP server so a user's own AI tool can send a plan straight to the app |

## 9. What is measured, and what is not

Recorded per chunk in `STATUS.md`:

- verifier rounds before PASS;
- which files you wrote;
- your recall-check answers, right or wrong;
- the improvement made in the retro.

Stated plainly: these numbers show how the workflow behaves.
They do not prove that it improves learning.
That claim would need a proper study, and the published project will say so.

## 10. Risks

| Risk | Guard |
|---|---|
| Building the workflow becomes more interesting than building the product. | Workflow changes happen only in step 6, at most one per chunk. |
| Too many skills and instructions, which research shows lowers results. | Start with one skill. Every retro asks what can be deleted. |
| Approvals become a reflex. | Gates require an artifact, and small work takes the fast lane. |
| The AI writes your reserved files anyway through another route. | The hook covers the edit tools; the verifier also checks who wrote the reserved files. |
| Hooks behave differently on Windows, macOS and Linux. | Tested on Windows here; portability is a requirement before release. |
| The workflow is over-fitted to this project. | Section 6's rules, and the second-project test before release. |

## 11. Sources

Gathered by research agents on 13 Dec 2026; I did not re-open each one myself.

- Skills, subagents, hooks, plugins, output styles and plugin evals: https://code.claude.com/docs/en/skills.md , https://code.claude.com/docs/en/sub-agents.md , https://code.claude.com/docs/en/hooks-guide.md , https://code.claude.com/docs/en/plugins/create.md , https://code.claude.com/docs/en/output-styles.md , https://code.claude.com/docs/en/plugin-evals.md
- Best practices: https://code.claude.com/docs/en/best-practices
- AI assistance and coding skill formation: https://www.anthropic.com/research/AI-assistance-coding-skills
- Guard-railed vs unguarded AI help: https://doi.org/10.1073/pnas.2422633122
- Explain before reveal: https://arxiv.org/abs/2410.08922
- Agents grading their own work: https://www.anthropic.com/engineering/harness-design-long-running-apps
- Instruction files that are too long: https://arxiv.org/abs/2602.11988 , https://www.humanlayer.dev/blog/writing-a-good-claude-md
- Skill authoring guidance: https://platform.claude.com/docs/en/agents-and-tools/agent-skills/best-practices
- Existing workflows: https://github.com/github/spec-kit , https://github.com/bmad-code-org/BMAD-METHOD , https://github.com/obra/superpowers , https://github.com/EveryInc/compound-engineering-plugin
