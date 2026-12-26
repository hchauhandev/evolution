-- Google's permanent id for a person. The email address is not used, because it can change or pass to someone else.
alter table app_user add column google_subject text;

-- People from before sign-in exist only as local sample data. They keep their rows, but nobody can sign in as them.
update app_user set google_subject = 'before-sign-in-' || id;

alter table app_user alter column google_subject set not null;
alter table app_user add constraint app_user_google_subject_key unique (google_subject);
