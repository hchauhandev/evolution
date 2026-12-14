# Step 4 - Verify

Three separate checks.
Each catches what the others miss.

## 1. The machine

Run the project's full check from the profile.
If it fails, go back to step 3.

## 2. The independent verifier

The verifier must judge the work, not the story of the work.

1. Record the working tree: run `git status --porcelain` and keep the output.
2. Launch the `chunk-verifier` agent. Give it only:
   - the acceptance checks, copied from the brief;
   - the chunk's starting commit from the status row, and the builder's commits since then. Give commit ids, not a description: a statement such as "those changes were there before" is a claim, and the verifier will not accept it;
   - the path of the profile;
   - the path of the reserved-files list as it stood in step 2, to confirm who wrote those files;
   - on a later round, the previous `verify-N.md`.
3. Do not give it the conversation, a summary of how the work was built, or any claim about what works.
4. Save its report word for word as `docs/chunks/<chunk-id>/verify-N.md`. Do not edit or shorten it.
5. Run `git status --porcelain` again. If a tracked file changed during the run, the verdict is void: tell the developer and run the round again.

Reading the verdict:

- **PASS** only when every check is PASS.
- A check marked **NOT VERIFIED** is not a pass. Either make it testable or ask the developer to test it by hand and record what they saw.
- **FAIL** goes back to step 3 with the verifier's list. Add one to the round count in the status row.
- After three FAIL rounds on one chunk, stop. Bring the problem to the developer.

Never argue with the verifier's findings in the report file.
If a finding is wrong, say so to the developer and let them decide.

## 3. The developer

- The developer runs the demo themselves, following the steps in the brief.
- Then ask two or three explain-back questions about what was built. One is always a debugging exercise: describe a realistic symptom in the new code and ask where they would look and why.
- Save their answers in their own words as `explain-back.md`.
- Where an answer shows a gap, explain it, and add that point to the recall questions in step 5.

## Gate

- The latest `verify-N.md` says PASS.
- `explain-back.md` exists in the developer's words.

Then update the status row to step 5.
