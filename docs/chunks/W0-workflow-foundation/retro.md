# Chunk W0 - Retro

14 Dec 2026.
A look back at the workflow, not at the product.

## 1. What was done by hand for the second or third time

| Task | Times | What happens |
|---|---|---|
| Search the generic pieces for project words | 3 | Now done by the sync script in the workflow's own repository. No skill needed. |
| Save a verifier report word for word | 3 | Due. The AI retypes the whole report each time, which is slow and could introduce a slip. Carried to the next retro: let the verifier write its own report file and nothing else. That is a change to the guard, so it needs the developer. |
| Check a tool's behaviour in its documentation before designing with it | 3 | Due. Carried to the next retro. |

## 2. Where the AI went wrong, and what allowed it

- **It gave the developer the wrong files to write.** The split rule said "give the developer the parts that carry the chunk's main idea". In a setup chunk the main idea is tooling, and he had already said the application comes first. Nothing made the AI check the split against his stated priority.
- **It started the toy chunk on top of uncommitted changes.** Nothing in the loop said a chunk begins from a commit. The verifier could not tell old changes from new ones.
- **It built before the developer's file was committed.** The step 2 gate mentioned saving work but did not require it before the build.
- **It committed other work while the toy chunk was open.** W0's records and the notes on the new repository landed inside the toy's range, and round 3 failed on it.
- **It predicted a new conversation would be needed** for the hook and the agent to load. Both loaded in the same conversation. The claim was not checked before it was written down.

Three of the five are the same gap: the loop had no idea of a chunk's starting point.

## 3. Where a gate felt like a formality

- The explain-back was asked twice and not answered, and the chunk closed anyway.
- The design questions were all delegated.

Both happened in a chunk about tooling the developer did not want to study.
Whether these gates are real will be seen in chunk 0, on application work he does want.
No change now; watch it.

## 4. What did nothing useful

- `your-turn.md` in a chunk with no file for the developer. A chunk without application code should skip step 2, not record it as dropped.
- The toy chunk's own acceptance check "no file outside these folders was changed" was written as if the toy ran alone. It did not.

## 5. How much help the developer needed in step 2

Not measured. He wrote no file in this chunk.

## The one improvement

**A chunk starts from a commit, and the developer's files are committed before the build.**

Changed in the `chunk` skill:

- A new rule in `SKILL.md`: the working tree is clean before step 2, the starting commit is written in the status row, and nothing from other work is committed while the chunk is open.
- The gate of step 2 now asks for the developer's files in a commit that holds only those files, made before the AI builds.
- Step 4 now gives the verifier the starting commit and the builder's commits, not a description of what changed.

This is the change that would have turned rounds 2 and 3 into a PASS, and chunk 0 would have hit the same gap on its first build.

## Noted, not done now

- The developer's files are application code only. Recorded in this project's profile, because it is this developer's choice, not a rule for every project.
- A chunk with no application code skips step 2.
- The verifier should write paths relative to the project, not full paths from the machine. Needed before this repository is made public. Text for the developer to paste will be given then.
- The verifier tries chained commands first and is refused each time. One line in its instructions would save a call per run.
- Let the verifier write its own report file.
- A fixed word for "the developer closed this gate without passing it", so the status file can say so in one consistent way.

## Numbers

| Measure | Value |
|---|---|
| Verifier rounds | 3 on the toy chunk, plus 1 probe |
| Files written by the developer | 1 (`owner-note.txt`, one line) |
| Recall answers | none; first chunk |
| Acceptance checks met | 13 of 16 |
| Improvement made | a chunk starts from a commit |

These numbers describe what happened.
They do not show that the workflow improves learning.
