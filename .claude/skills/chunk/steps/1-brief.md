# Step 1 - Brief

Nothing is built in this step.
Its output is `docs/chunks/<chunk-id>/brief.md`, plus the developer's words in `answers.md`.

## 1. Recall check

Ask two or three short questions taken from the recall files of earlier chunks (`recall.md` in their folders).
Ask them before explaining anything new.
Record each answer in `answers.md` as right, partly right or wrong, without judgement.
Skip this in the first chunk of a project.

## 2. Choose the lane

Say whether this chunk is full lane or fast lane, and why, in one line.

## 3. Explain the concept

- Use plain words, and tie the topic to what the developer already knows (the profile describes their background).
- Say why the topic matters in real systems, in a few lines.
- State any fact about a tool or version only after checking it, and list the sources at the end of the brief.

## 4. Ask before you show

Write three to six design questions about the real choices in this chunk.
Good questions have more than one defensible answer and a cost on each side.
Write the brief with the design section reading "Revealed after your answers", then stop and wait.

- Save the developer's answers word for word in `answers.md`.
- A guess is a valid answer. So is "you decide": record it as delegated, with their words.
- Do not hint at your own design while asking.

## 5. Reveal the design

- Show the design, with a diagram where it helps and the list of files to create or change.
- Go through the developer's answers one by one: where they matched, where the design differs, and the reason.
- Mark each choice as the developer's or the AI's.
- State the honest limits of the design.

## 6. The split

- List the files the developer writes and the files the AI writes, with a reason for each of the developer's.
- Give the developer the parts that carry the chunk's main idea, not the boilerplate.
- As the developer has shown they know a topic, give them more of it next time.
- Give the exact lines to paste into `docs/workflow/reserved-files.txt`. The developer pastes them.

## 7. Acceptance checks

Write a numbered list of checks that an independent agent can test without talking to anyone.
Each check names something observable: a command and its result, a response, a file, a refusal.
Avoid checks like "works well" or "is clean".

## Gate

All three must be true:

- `answers.md` holds the developer's answers, or their delegation, in their words.
- The developer has agreed the design and the split.
- The developer has agreed the acceptance checks.

Then update the status row: step 2, waiting on the developer, naming their files.
