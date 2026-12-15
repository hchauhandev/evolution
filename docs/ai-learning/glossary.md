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

## Part 1 - One call (15 Dec 2026)

Field names and status codes are Anthropic's, checked against its documentation on 15 Dec 2026.
Other providers use different names for the same ideas.

| Term | Definition |
|---|---|
| Message | One entry in the conversation: a role and some content. |
| Role | Who a message is from. `user` is everything from our side, including data our application adds. `assistant` is the model's earlier output. |
| Content block | A message's content is a list of typed pieces: text, an image, a tool call, a tool result. A reply is such a list too, so the text is read from its text blocks. |
| Usage | The token counts reported in every reply: tokens read (input) and tokens written (output). It is the basis of the bill. |
| API key | A secret string that identifies the account that pays. It is sent in a request header by our backend, and never reaches a browser. |
| Rate limit | The provider's cap on requests or tokens per minute for an account. Going over it returns status 429. |
| Retryable error | A failure that may succeed if the same request is sent again: 429, 500, 504, 529, a time-out or a dropped connection. A 400, 401, 403, 404 or 413 will fail again unchanged. |
| Backoff | Waiting between retries, with the wait growing each attempt, so a struggling service is not hit harder. |
| Request id | An id the provider returns with every response. It is logged so one call can be traced and reported. |
| Time-out | The longest our code waits for a reply before giving up. We set it; the provider's own limit is far longer. |
| JSON Schema | A standard way to describe the shape of JSON: its fields, their types and which are required. |
| Structured output | A feature where a JSON Schema is sent with the request and the provider restricts generation so the reply is valid JSON that fits it. It guarantees shape, not truth. A refused or cut-off reply can still break it. |
| Port and adapter | The port is our own interface, named for what the application needs. The adapter is the class that implements it by calling one provider. Only the adapter knows the provider's field names. |
| Fake model | A second implementation of the port that returns prepared replies with no network. Tests run against it. |
| Call log | One record per model call: model, input and output tokens, time taken, stop reason, request id, prompt version and outcome. Never the key. |
| Spring AI | Spring's library for calling models. Its `ChatClient` builds the request, maps a reply to a Java type and streams, across several providers. |
