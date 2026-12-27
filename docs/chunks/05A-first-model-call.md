# Chunk 5A - First call to a model

Started 27 Dec 2026.

## The plan

You type a goal on the page and get the names of seven stages for it, written by a model and checked by our code.

- The developer writes all the code (L27 in the plan).
- The AI explains, sets the steps and reviews.

The steps, in order:

1. Create the key, check the real limits, and make one raw call from the terminal.
2. Write our own interface, the fake model, and the stage outline with its tests.
3. Write the Groq adapter with `RestClient`: time-outs, errors and one retry.
4. Record every call, and add the off switch and the daily limit.
5. Add the address and the small form on the page.
6. Compare the client with Spring AI in a decision record.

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
| AI stays off online until chunk 6A | Anybody with a Google account can sign in, and the laptop and the online app share one Groq limit | It cannot be tried on a phone yet |

## Measured on the first real call, 27 Dec 2026

- The account's limits are 100 requests a day and 8,000 tokens a minute.
- The request took 179 tokens and the reply 111, of which 18 were the model's thinking. So thinking counts as output.
- Groq worked on it for 0.17 seconds, after 0.32 seconds of waiting in its queue.
