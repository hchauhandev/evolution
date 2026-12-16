# Step 1 - Plan

Agree what gets built, in chat, in one short message.

## The message

Keep it to what the developer needs to decide:

- **What we are building**, and what they will be able to run and see at the end.
- **The idea behind it**, in a few plain sentences, tied to what they already know (see the profile).
- **How it fits together**: the main parts, with a small diagram only if it makes things clearer.
- **The real choices**, each with a recommendation and its cost. Leave out choices with only one sensible answer.
- **Who writes what.** Give the developer the part worth learning, not the boilerplate.
- **What "done" means**: a short list of checks that can be tested by running a command or reading a file.

Check every fact about a tool or a version before stating it.

## Get the setup out of the way now

Anything only the developer can do is asked for here, once, not in the middle of the chunk:

- accounts, secrets and installs;
- commands the verifier needs that are not yet in `docs/workflow/verifier-commands.txt`. Go through the "done" list one line at a time and work out which command proves it. Give all missing lines together, as one command to run;
- files to reserve, only if the developer wants the guard to lock their part.

Prefer checks that the commands already on the list can prove.

## Ends when

The developer says yes, or "you decide".

Then write `docs/chunks/<chunk-id>.md` with the agreed plan in a few lines and the "done" list, and update the status row.
