# AI integration - concept map

The path from "I use AI chat tools" to "I can design and build AI into a backend system".
The `ai-mentor` skill walks through them in this order, a part at a time, at a fast pace.
A concept is marked walked through once its exact definition is in `glossary.md`.
It is covered again, in depth, in the chunk where you write the code for it.

The subject is AI as a part of a software system.
It is not machine-learning theory or model training.

## Part 0 - Foundations (no product code; before chunk 5A)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 0.1 | A model as a system component | What is it, seen from a backend? Text in, text out, nothing remembered between calls. | walked through 15 Dec 2026 |
| 0.2 | Tokens | What does a model actually read and write, and why does everything get counted in tokens? | walked through 15 Dec 2026 |
| 0.3 | The context limit | How much can go into one call, and what happens at the edge? | walked through 15 Dec 2026 |
| 0.4 | Why two runs differ | Where does the randomness come from, and what does "temperature" change? | walked through 15 Dec 2026 |
| 0.5 | Model, chat app, API, library | What is the difference between the chat tool you use, the model behind it, the provider's API and a library such as Spring AI? | walked through 15 Dec 2026 |
| 0.6 | How it is priced and how fast it is | What decides the cost and the wait of one call? | walked through 15 Dec 2026 |
| 0.7 | How models fail | Made-up answers, refusals, cut-off replies, ignoring an instruction. What does each look like? | walked through 15 Dec 2026 |

## Part 1 - One call (chunk 5A)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 1.1 | The request | What are messages, roles and the system prompt? | walked through 15 Dec 2026 |
| 1.2 | The reply | What comes back besides the text: the stop reason and the token usage? | walked through 15 Dec 2026 |
| 1.3 | Keys and secrets | Where does an API key live, and where must it never appear? | walked through 15 Dec 2026 |
| 1.4 | No memory | If the model remembers nothing, how does a chat "remember"? | walked through 15 Dec 2026 |
| 1.5 | Errors, limits, time-outs, retries | What fails, which failures are worth retrying, and how long do you wait? | walked through 15 Dec 2026 |
| 1.6 | Structured output | How do you get JSON that matches a schema instead of free text? | walked through 15 Dec 2026 |
| 1.7 | Our interface around the provider | Why does the rest of the app never talk to the provider directly? | walked through 15 Dec 2026 |
| 1.8 | Testing with a fake model | How do you test code whose collaborator answers differently each time? | walked through 15 Dec 2026 |
| 1.9 | Logging tokens, time and cost | What do you record on every call, and why from the first day? | walked through 15 Dec 2026 |
| 1.10 | Hand-written client or a library | What does Spring AI do for you, and when is it worth it? | walked through 15 Dec 2026 |

## Part 2 - A reliable feature (chunks 6A and 6B, the plan builder)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 2.1 | A prompt is an interface | What makes a prompt clear, and how is writing one like designing an API? | walked through 15 Dec 2026 |
| 2.2 | Examples in the prompt | When do a few examples help, and when do they harm? | walked through 15 Dec 2026 |
| 2.3 | Chained prompts | Why split one big job into several calls, and how do the calls pass work on? | walked through 15 Dec 2026 |
| 2.4 | Validate and repair | What do you do when the reply breaks the rules? | walked through 15 Dec 2026 |
| 2.5 | Evals | How do you know a prompt change made things better and not worse? | walked through 15 Dec 2026 |
| 2.6 | Prompt versions | Where do prompts live, and how are they changed safely? | walked through 15 Dec 2026 |
| 2.7 | Streaming | How does the page show progress while the model is still writing? | walked through 15 Dec 2026 |
| 2.8 | Prompt injection | What happens when the text a user pastes contains instructions? | walked through 15 Dec 2026 |
| 2.9 | Limits and budgets | How do you stop one user, or one bug, from spending the month's money? | walked through 15 Dec 2026 |

## Part 3 - Small, fast jobs (chunk 11A, the quick log)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 3.1 | Extraction and classification | How do you turn a sentence into fields reliably? | not started |
| 3.2 | Choosing a model | Small or large, fast or careful: how do you pick for a given job? | not started |
| 3.3 | Confidence and fallback | What does the app do when the model is not sure? | not started |
| 3.4 | Caching | When can a reply be reused, and what is prompt caching? | not started |

## Part 4 - Tools and agents (chunk 12A, the rework assistant)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 4.1 | Tool calling | How does a model "use" your code when it can only write text? | not started |
| 4.2 | Designing tools | What makes a tool easy for a model to use correctly? | not started |
| 4.3 | The agent loop | What is an agent, underneath? When does the loop stop? | not started |
| 4.4 | Human approval | Where must a person confirm, and how is that built in? | not started |
| 4.5 | Workflow or agent | When is a fixed sequence of calls better than letting the model choose? | not started |

## Part 5 - Your system as a tool for someone else's AI (chunks 17 and 18)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 5.1 | What MCP is | Why did a standard appear, and who are the host, the client and the server? | not started |
| 5.2 | Tools, resources and prompts | What can a server offer? | not started |
| 5.3 | Access for an AI caller | How does a user let an AI tool act for them, and take that back? | not started |
| 5.4 | An API whose caller is an AI | How is that different from an API for a front end? | not started |

## Part 6 - Conversation (chunk 19, the coach chatbot)

| # | Concept | The question it answers | State |
|---|---|---|---|
| 6.1 | Conversation state | How is a long chat kept, trimmed and summarised? | not started |
| 6.2 | A persona | How does a system prompt shape a voice, and where does it fail? | not started |
| 6.3 | Safety in open chat | What can go wrong when the user can say anything? | not started |
| 6.4 | Embeddings and retrieval (RAG) | What are they, and when do they beat putting everything in the prompt? Tried here as an experiment. | not started |

## Running through all parts

These are not single lessons.
They come back in every part.

- A model's reply is a draft, never a fact.
- The model proposes, the code decides.
- Text sent to a model is data, and may carry instructions.
- The same input can give different output.
- Every call costs money and time.
- The system works with AI switched off.
