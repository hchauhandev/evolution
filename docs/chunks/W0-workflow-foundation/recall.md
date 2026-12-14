# Chunk W0 - Recall questions

Asked at the start of a later chunk's brief, before anything new is explained.

1. **An instruction file tells the AI not to edit a file. A hook refuses the edit. What is the difference in what you can rely on?**
   An instruction is a request the AI usually follows. A hook is run by the app before the action and can block it. Instructions ask, hooks enforce.

2. **The verifier reports a check as NOT VERIFIED and says a command was refused. Which file do you look at, and what do you change?**
   `docs/workflow/verifier-commands.txt`. The verifier may run only commands listed there, character for character, so the exact command is added as a new line. Only the developer can edit that file.

3. **The guard cannot read its list of reserved files. Does it allow the edit or block it, and why?**
   It blocks. "Nothing is reserved" and "cannot tell what is reserved" are different, and a guard that lets everything through when broken makes you believe you are protected when you are not.

4. **Why is the verifier told nothing about how the work was built?**
   An agent handed a claim tends to return it confirmed. Given only the checks and the changes, its verdict rests on what it observes.

5. **In the toy run, the verifier refused to pass a check that the AI "knew" was fine. Name one of the two times, and what it needed instead.**
   Either: it would not accept that uncommitted changes were older than the chunk, and needed a commit as the starting point. Or: it would not accept that a file was the developer's while the file had no history, and needed the developer's own commit.
