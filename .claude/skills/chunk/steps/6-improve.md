# Step 6 - Improve

A short look back at the workflow itself, not at the product.
Its output is `docs/chunks/<chunk-id>/retro.md`.

## Questions to answer

1. What was done by hand for the second or third time? Check `docs/workflow/repeat-log.md`.
2. Where did the AI go wrong, and which missing instruction or check allowed it?
3. Where did a gate feel like a formality? What would make it real?
4. Which instruction, skill or check did nothing useful and can be removed?
5. How much help did the developer need in step 2 (which rung of the ladder)? Should they be given more next time?

## The rule of three

- First time a task appears: do it by hand, together.
- Second time: note it in the repeat log.
- Third time: extract it into a skill. Write at least three test cases for the skill before writing the skill's text.

A skill that is specific to this project is kept apart from the generic pieces.

## One improvement, at most

Pick the single change that would help the next chunk most: a new skill, a sharper instruction, a new check, or a deletion.
Make that one change and describe it in the retro.
Note the others for later.
If the change touches one of the guard's files, give the developer the exact text to paste.

## Keep the generic pieces generic

The files listed in `docs/workflow/generic-pieces.txt` must work in any project.
Search them for the project words listed in the profile, as whole words.
Remove any that crept in.

## Numbers for the status row

Record the verifier rounds, which files the developer wrote, the recall answers, and the improvement made.
These show how the workflow behaves.
They do not prove that it improves learning, and no report should claim so.

## Gate

`retro.md` is written.
Then mark the chunk done in the status file.
