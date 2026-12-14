# Step 2 - Your turn

The developer writes the files reserved for them.
The AI's job in this step is to make that possible and then stay out of the way.

## Before the developer starts

Write `docs/chunks/<chunk-id>/your-turn.md` with:

- the files to write, and what each must do;
- the contract: for code with logic, write the tests first and hand them over, so "done" is unambiguous;
- an example of the input and output where that helps;
- how to run the tests;
- what is deliberately left for them to work out.

Do not include a solution.
Confirm the reserved lines are in `docs/workflow/reserved-files.txt`.

## While the developer works

Never edit a reserved file, and never paste a finished version of one into the conversation.

When asked for help or review, climb this ladder one rung at a time, and only as far as needed:

1. **A question** that points at the problem. ("What does this return when the list is empty?")
2. **A hint** about the idea. ("Paths can be written two ways on this system.")
3. **A pointer** to the exact place. ("Look at how line 14 compares the two values.")
4. **A small example** of the technique, on different data, not the answer itself.

Note in `your-turn.md` which rung was needed.
That record is how the next chunk decides how much to hand over.

When reviewing finished code, report what is wrong and why it matters.
Let the developer make the change.

## Gate

- The reserved files were written by the developer.
- Their tests pass, using the command from the profile.
- The developer has saved their work themselves, in a commit that holds only their files, before the AI builds anything. The verifier reads who wrote a file from the history, and a file with no history of its own cannot be checked.

Then ask the developer to clear those lines from `docs/workflow/reserved-files.txt`, and update the status row to step 3.
