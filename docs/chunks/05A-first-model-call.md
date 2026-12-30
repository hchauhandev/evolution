# Chunk 5A - First call to a model

Started 27 Dec 2026, finished 30 Dec 2026.

## The plan

You type a goal on the page and get the names of seven stages for it, written by a model and checked by our code.
The developer decides and owns all of the code (L27 in the plan), and the AI wrote the parts it was asked to write.

## Done when

1. `./mvnw verify` passes with no key and no call to Groq.
2. Tests cover a good reply, a cut-off reply, a wrong number of stages, a time-out, a 429 and a wrong key.
3. With AI switched off, the app starts and the plans still work.
4. A real call leaves a record with its tokens and time, and without the goal or the key.
5. At the daily limit, nothing is sent to Groq.
6. Only the adapter knows Groq's field names, and an architecture test proves it.
7. A person who is not signed in is refused, and no key is in the repository's history.

## Key decisions

| Decision | Reason | Cost |
|---|---|---|
| One general "ask the model" interface | Limits, records and the off switch live in one place for every later AI feature | The interface has to carry the schema of the answer |
| Every call is a row in the database | The free host puts the app to sleep, and a count in memory would be lost | One migration |
| The row is written before the question is sent | It counts even if the app stops while the model is thinking | Two short writes for each question |
| The limit counts the last 24 hours, not a calendar day | A burst before midnight and one after it cannot add up to more than Groq allows | A person cannot be told one fixed time when it is free again |
| The retry is outside the limit and the records | The second try reaches Groq too, so it needs its own row and its own place in the limit | One more small class |
| The page hides the form while AI is off | A button that can only fail is worse than none | `/api/me` also says whether AI is on |
| The log gets the reason of a failure, never its cause | The cause can repeat what the person wrote | Groq's own explanation is not in the log, so an odd failure takes longer to investigate |
| Our own client stays, and Spring AI is not used ([0005](../decisions/0005-our-own-model-client-not-spring-ai.md)) | It would save only the easy part, and would ask Groq again without our records and limit seeing it | We write streaming and tool calls ourselves, or decide again when we need them |
| AI stays off online until chunk 6A | Anybody with a Google account can sign in, and the laptop and the online app share one Groq limit | It cannot be tried on a phone yet |

## What was built

- `LanguageModel`, our own way to ask any model, and around it the off switch, the daily limit of 80, one row for each question, and one second try.
- The Groq adapter, the only part that knows Groq. It turns every failure into one of our own two kinds: no answer, or an answer we cannot use.
- `POST /api/stage-outlines` and a small form on the page. The answer is shown and not saved.

## Learned from the real Groq

- The account allows 100 requests a day and 8,000 tokens a minute, and the model's thinking counts as output.
- An answer that reaches the token limit comes back as an error 400 with the code `json_validate_failed`, without token counts.
- One question takes about 190 tokens in, 94 to 128 out, and 0.4 to 0.8 seconds.

## Not done or not checked

- The live test for a cut-off answer was corrected, but has not run against the real Groq since.
- Two people who ask at the same moment can both get the last place under the limit. It is 80 and not 100 for that reason.
- One person can use up the whole day for everybody. The limit per person comes in chunk 6B.

## Verdict

One verifier round: 6 checks PASS, 0 FAIL, 1 NOT VERIFIED.
The open one was number 4, because the verifier cannot call Groq.
The developer's own real questions settled it: their rows hold the tokens and the time, and no goal or key.
