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

### The same ideas in Groq's API

The app's first provider is Groq, whose API follows the OpenAI format.
Checked against Groq's documentation on 27 Dec 2026.

| Idea | Anthropic's name | Groq's name |
|---|---|---|
| System prompt | its own `system` field | the first entry in `messages`, with the role `system` |
| Cap on the reply's length | `max_tokens` | `max_completion_tokens`; `max_tokens` is deprecated |
| Stop reason | `stop_reason` | `finish_reason`, inside `choices[0]` |
| Where the text is | the text blocks in `content` | `choices[0].message.content` |
| Token counts | `usage.input_tokens` and `usage.output_tokens` | `usage.prompt_tokens` and `usage.completion_tokens` |
| Request id | the `request-id` header | `x_groq.id`, in the body |

| Term | Definition |
|---|---|
| Strict mode | A setting of structured output in which the provider only lets the model produce tokens that keep the reply valid for the schema. Without it the model tries to follow the schema and may fail. On Groq it needs every field listed as required and `additionalProperties` set to false. |
| Reasoning model | A model that first writes tokens for itself to work through the task, and then the answer. Those tokens take time and are counted as output. |

## Part 2 - A reliable feature (15 Dec 2026)

Streaming event names are Anthropic's, checked against its documentation on 15 Dec 2026.

| Term | Definition |
|---|---|
| Prompt template | A prompt's fixed text with named slots that our code fills in for each request. The fixed text is ours; the slots hold data. |
| Delimiter | A marker, such as an XML-style tag, that separates the parts of a prompt, so the model can tell instructions from data. It helps the model read; it is not a security boundary. |
| Few-shot examples | Sample inputs with the wanted outputs, placed in the prompt to show the format and style expected. Zero-shot means no examples. |
| Prompt chaining | Doing one job as several model calls in a fixed order, where our code takes the output of one call, checks it and puts it into the next. |
| Validation | Our code checking a reply against rules, after parsing: both the shape and the business rules that a schema cannot express. |
| Repair | A further call that sends the failed reply back with the exact validation errors and asks for a corrected one. The number of attempts is capped. |
| Eval | A repeatable, scored test of output quality: a fixed set of inputs, a grader and a resulting score. It is run against the real model, unlike a unit test. |
| Test set | The fixed inputs an eval runs on, each with what a good output must contain. It includes ordinary cases, edge cases and past failures. |
| Grader | The thing that scores one output in an eval. Code-graded is a rule in code, LLM-graded is a second model call with a rubric, human-graded is a person. |
| Regression | A case that used to pass and now fails after a change to the prompt, the model or the code. |
| Prompt version | An identifier for the exact text of a prompt template. It is written to the call log, so every reply can be traced to the prompt that produced it. |
| Server-sent events (SSE) | The HTTP format used for streaming: the response stays open and the server sends a series of named events. |
| Stream events | In order: `message_start`, then for each content block `content_block_start`, one or more `content_block_delta`, `content_block_stop`, then `message_delta`, then `message_stop`. Text arrives in `text_delta` pieces. The stop reason and the output token count arrive in `message_delta`, at the end. |
| Prompt injection | Input that changes the model's behaviour in a way the application did not intend, because the model cannot reliably tell instructions from data. |
| Direct injection | The injected text is typed by the user who is talking to the model. |
| Indirect injection | The injected text sits in content the application fetched or was given: a pasted document, a web page, a file, a tool result. |
| Least privilege | Giving the model call only the data and the actions the job needs, so a hijacked reply can do little. |
| Quota | Our own cap on how much one user may use in a period, counted in calls or tokens. It is separate from the provider's rate limit, which is per account. |
| Budget | A cap on total spending in a period, enforced by our code before a call is made. |
| Kill switch | A setting that turns every AI feature off at once without a deploy. The product keeps working without them. |
