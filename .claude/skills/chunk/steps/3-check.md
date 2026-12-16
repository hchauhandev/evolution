# Step 3 - Check

The developer does nothing in this step unless something fails.

1. Run the project's full check from the profile.
2. Run `git status --porcelain` and keep the output.
3. Launch the `chunk-verifier` agent. Give it only:
   - the "done" list from the chunk's note, as numbered checks;
   - the starting commit from the status row, and the commits since then, as ids;
   - the path of the profile and of the reserved-files list;
   - on a later round, the previous report, pasted into the message.
4. Do not give it the conversation, a summary of how the work was built, or any claim about what works.
5. Run `git status --porcelain` again. If a tracked file changed during the run, the verdict does not count: run it again.

## Reading the verdict

- **PASS** only when every check is PASS. Go on to step 4 without stopping.
- **FAIL** goes back to step 2. Fix it and run the verifier again.
- **NOT VERIFIED** is not a pass. Make the check testable, or ask the developer to look at that one thing.
- After three rounds without a PASS, stop and bring the problem to the developer.

Do not save the report.
Tell the developer the verdict in one line, and describe only what failed.
If a finding looks wrong, say so and let the developer decide.
