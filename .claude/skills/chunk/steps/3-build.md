# Step 3 - Build

The AI writes the rest of the chunk.

## How to build

- Work in small steps that can each be read in a few minutes. Save each one the way the project does it, using the message style in the profile.
- For code with logic, write the test first.
- Follow the standards the profile points to.
- Before using a library, a tool or a setting, confirm how it behaves in its documentation.
- Add a design pattern only when the problem it solves is visible in the code. Record it where the profile says.
- Keep to this chunk. If something from a later chunk seems needed, stop and ask.
- If something unplanned appears (a missing decision, a surprise in a tool, a failing check you did not cause), stop and tell the developer. Do not work around it.
- Never edit a reserved file or one of the guard's files. If a change there is needed, give the developer the exact text.

## Keep the repeat log

When you do something by hand that is likely to come up again, add or update its line in `docs/workflow/repeat-log.md`.
Step 6 uses that log to decide whether a skill should be extracted.

## Gate

The project's full check, as named in the profile, passes.
Run it and keep the output.
A failing or skipped check is never reported as passing.

Then update the status row to step 4.
