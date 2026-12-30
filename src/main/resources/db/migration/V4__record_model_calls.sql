-- One row for every question sent to a language model. It never holds the question, the answer or who asked.
create table model_call (
    id             uuid        primary key default uuidv7(),
    model          text        not null,
    prompt_version text        not null,
    outcome        text        not null,
    -- Empty while the model is still thinking. The token counts stay empty when the provider does not tell them.
    duration_ms    bigint,
    input_tokens   integer,
    output_tokens  integer,
    request_id     text,
    created_at     timestamptz not null default now()
);

-- Before every question, the daily limit counts the rows of the last 24 hours.
create index model_call_created_at_idx on model_call (created_at);
