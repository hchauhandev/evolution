# Design patterns used

A pattern is added only when the problem it solves has shown up in the code.

Each entry says:

- the problem that appeared;
- the pattern;
- where it lives in the code;
- what the code would look like without it.

## Repository

- **Problem:** the rest of the app needs "the plans of this user", not SQL and connections.
- **Pattern:** an interface that answers in terms of plans and hides how they are stored. Spring Data writes the class behind it at startup.
- **Where:** `PlanRepository` and `AppUserRepository`, in `adapters/database`.
- **Without it:** every use case would hold its own SQL and turn rows into objects itself.

## Adapter

- **Problem:** Google describes a person in its own way, and the rest of the app knows only our people.
- **Pattern:** one class that fits between the two and translates.
- **Where:** `GoogleUserAdapter` in `web/security`. Spring Security calls it with Google's identity token, and it answers with a `SignedInUser`, which carries our id.
- **Without it:** every controller would read Google's token and look the person up itself.

The same pattern a second time, for the language model:

- **Problem:** Groq has its own names for everything, such as `finish_reason` and `max_completion_tokens`, and another provider will have others.
- **Where:** `GroqLanguageModel` in `adapters/groq`. The app asks through `LanguageModel`, with a `ModelRequest` and a `ModelReply` in our own words. An architecture test keeps every other package away from the Groq classes.
- **Without it:** each AI feature would know Groq's JSON, no test could run without a key, and a second provider would mean changing all of them.

## Decorator

- **Problem:** a question to a model needs an off switch, a daily limit, a record and a second try. None of that is about Groq, and none of it is about plans.
- **Pattern:** a class that has the same interface as the thing it wraps, and does its own work before and after passing the call on.
- **Where:** `RetryingLanguageModel` around `GuardedLanguageModel` around the provider, put together in `AiConfiguration`. All of them are a `LanguageModel`, so `StageOutlineService` does not notice. The order matters: the retry is on the outside, so a second try is counted and written down too.
- **Without it:** every provider would repeat these rules, or every AI feature would have to remember them.
