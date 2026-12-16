# Step 2 - Build

The developer writes their part, and the AI writes the rest.

## Before anything is written

The working tree is clean.
Write the starting commit in the status row.

## The developer's part

- Say which files are theirs, what each must do, and how to run the tests.
- For code with logic, hand over the tests first, so "done" is clear. If writing the tests is part of what they want to learn, describe the cases instead.
- When they ask for help, start with a hint. Show the answer when they ask for it.
- When reviewing, say plainly what is wrong and why. Let them make the change.
- They commit their own files.

The AI does not wait if its own part does not depend on theirs.

## The AI's part

- Work in small commits that can each be read in a few minutes, in the project's message style.
- For code with logic, write the test first.
- Follow the standards the profile points to.
- Confirm how a library, tool or setting behaves in its documentation before using it.
- Add a design pattern only when the problem it solves is visible in the code.
- Keep to this chunk. If something unplanned appears, stop and say so.

## Ends when

Both parts are committed and the project's full check passes.
A failing or skipped check is never reported as passing.
