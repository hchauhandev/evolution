# 0005 - Our own client for the model, not Spring AI

Decided 30 Dec 2026, in chunk 5A.

## Situation

The first call to a model was written by hand, so that we could see what such a call is.
The plan (P12) lets Spring AI replace it only if it supports our Spring Boot version and makes the code simpler.
It does support it: Spring AI 2.1 is built on Spring Boot 4.2.
So this page is about the second condition.

## Options

1. Keep our own client.
2. Use Spring AI inside the Groq adapter only. The rest of the app still sees just `LanguageModel`.
3. Use Spring AI's `ChatClient` everywhere, in place of `LanguageModel` and the classes around it.

## What we compared

The Groq adapter was written a second time with Spring AI 2.1.1, outside this project.
Both versions then asked the same pretend Groq in 12 situations, such as a good answer, a cut-off, a time-out, a wrong key and a 429.

| | Our client | With Spring AI |
|---|---|---|
| The question Groq receives | Instructions, goal, schema, token limit | The same |
| Results | - | The same in 11 of 12. When Groq leaves out the token counts, it reports 0 and we refuse the answer. |
| Code in the adapter | 125 lines in 4 classes | 82 lines in 1 class |
| Libraries added to the app | None | 80 files, 108 MB. The whole app is 61 MB today. |
| First question after a start, on the laptop | 0.9 seconds | 2.5 seconds |

## Choice

Option 1.

Spring AI saves us the records that describe Groq's JSON.
It does not save the part that takes thought: what each failure means, how long to wait, and whether an answer may be used.
That code looks almost the same in both versions.

Two of its defaults would also work against our rules:

- **It asks again by itself, up to three more times.** `ModelCallLog` and the daily limit would see one question where Groq got four. When Groq said "wait 10 minutes", it asked again after 8 seconds. The setting `max-retries` must be 0.
- **Its typed answers promise less than they seem to.** Unless told otherwise, it only adds the schema to the prompt as text, and Groq does not enforce it. With its own validation switched on, it asked four times and then still returned an outline without stages. Our check in `StageOutlineService` would have to stay.

Option 3 loses more than option 2, because the off switch, the records and the limit would have to be built again in Spring AI's way.

## When to look again

- **Chunk 6B**, if the second provider needs much more than another small adapter.
- **Chunk 12A**, where the model may call our tools. Spring AI has that loop ready, with a pause for a person to approve a call.
- **Chunk 18**, the MCP server. That part of Spring AI is a separate library and does not need its client for models.
- **Chunk 19**, a chat with a memory and an answer that appears word by word.

Changing our mind stays cheap.
Only the Groq package would change, because everything else asks `LanguageModel`.

## Cost

When Groq changes its API, we have to notice and repair it ourselves.
Spring AI measures every call for monitoring tools; we have only the rows in `model_call`.
Our client cannot stream, call tools or send pictures, and each of those would have to be written.

## Checked on 29 Dec 2026

- [Groq is used through Spring AI's OpenAI module](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/groq.html)
- [Which modules retry, and how often](https://docs.spring.io/spring-ai/reference/resilience/retry.html)
- [Sending the schema to the provider is off by default](https://docs.spring.io/spring-ai/reference/structured-output/native.html)
- [Validation asks at most four times](https://docs.spring.io/spring-ai/reference/structured-output/validation.html)
- [Spring AI 2.1 and Spring Boot 4.2](https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html)
