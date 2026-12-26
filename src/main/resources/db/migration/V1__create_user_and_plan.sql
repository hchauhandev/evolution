-- One row per person. The Google sign-in columns come with the chunk that adds sign-in.
create table app_user (
    id         uuid        primary key default uuidv7(),
    created_at timestamptz not null default now()
);

create table plan (
    id            uuid        primary key default uuidv7(),
    owner_id      uuid        not null references app_user (id),
    title         text        not null,
    theme         text        not null,
    highest_stage integer     not null default 1 check (highest_stage >= 1),
    created_at    timestamptz not null default now()
);

-- PostgreSQL does not index a foreign key by itself, and "the plans of this user" is the most common question.
create index plan_owner_id_idx on plan (owner_id);
