# AI glossary

Exact definitions, written by the mentor as each part of the concept map is walked through.
If one turns out to be wrong or out of date, it is corrected here.

## Part 0 - Foundations (15 Dec 2026)

| Term | Definition |
|---|---|
| Model (LLM) | A program that takes a sequence of tokens and produces the next tokens, one at a time. It is trained once on a large body of text and then fixed. |
| Training | The one-time process that builds the model from data. It happens before release and is separate from using the model. |
| Inference | Running the finished model to produce output. Every API call is inference. Inference does not change the model. |
| Training cut-off | The date after which the model has seen no data. Anything later must be put into the request. |
| Provider | The company that hosts a model and sells access to it over an API. |
| Prompt | The input we write for one request: instructions, data and any earlier messages. |
| System prompt | The part of the prompt written by the application, not the end user. It sets the model's role and rules for the whole conversation. |
| Reply (completion) | The text the model generates for one request. |
| Context | Everything the model can see while producing a reply: the system prompt, all messages, any tool definitions and results, and its own output so far. |
| Stateless | The API keeps nothing between requests. The caller sends the whole conversation every time. |
| Token | The unit a model reads and writes: a piece of text, often part of a word. A tokenizer that belongs to the model splits text into tokens, so the same text has a different count on a different model. Limits and prices are counted in tokens. |
| Context window (context limit) | The largest number of tokens a model can handle in one request, input and output together. |
| `max_tokens` | A cap we set on the length of one reply. If the model reaches it, the reply is cut off and the stop reason says so. |
| Stop reason | A field in the reply that says why the model stopped: it finished, it hit `max_tokens`, it asked for a tool, or it refused. |
| Sampling | How the next token is picked. At each step the model gives every possible token a probability, and one is drawn from them. This is why two runs differ. |
| Temperature | A sampling setting that reshapes those probabilities before the draw. Low makes the likeliest token win more often. High gives more varied output. It does not make a model more or less correct. |
| Hallucination | Fluent, confident output that is false or invented. The API reports success, because the model cannot tell. |
| Refusal | The model declines to answer. It arrives as a normal successful reply, not as an error. |
| Latency | How long a call takes. It grows mainly with the number of output tokens. |
| Time to first token | How long until the first piece of the reply arrives. With streaming, this is the wait the user feels. |
| Streaming | The reply is sent piece by piece as it is generated, instead of all at once at the end. |
| Chat app | A product built around a model. It stores conversations, adds a system prompt, runs tools and may keep memory notes. None of that is the model. |
| SDK / library | Code that wraps the provider's API. Spring AI is one. It changes how the call is written, not what goes over the wire. |
