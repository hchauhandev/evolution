# 0004 - Sessions in the database, not our own tokens

Decided 26 Dec 2026, in chunk 4.

## Situation

Google tells the app who somebody is, once, at sign-in.
After that the app has to recognise the same person at every request.
The host stops the app after 15 quiet minutes, so anything kept in memory is lost several times a day.

## Options

1. A session kept in the app's memory.
2. A session kept in PostgreSQL. The browser holds only a random id, in a cookie.
3. A token of our own (a JWT) that says who the person is. The browser sends it back, and the app checks its signature and stores nothing.

## Choice

Option 2, with Spring Session.

- Signing out, or deleting a row, ends a session at once. A token stays valid until it expires, unless the app also keeps a list of cancelled ones, and then it stores something anyway.
- The page's scripts cannot read the cookie, so a script that sneaks into the page cannot copy it.
- Any copy of the app can answer any request, because the session is not in one copy's memory.

Our own tokens become right when something other than a browser calls the app.
That happens in chunk 17, with the user's own AI tool.

## Details that matter

- A person is recognised by Google's permanent id. An email address can change or pass to somebody else.
- A finished sign-in lasts 30 days after the last visit. An unfinished one is forgotten after 30 minutes, and a visitor who does not start one leaves no row.
- Browsers send a cookie along even when another website causes the request. A change therefore also needs a second value in a header, which only this app's own page can read.

## Cost

Every request of a signed-in person reads the database.
A session holds a stored Java object, so changing the fields of `SignedInUser` signs everybody out or breaks their sessions, and needs care.
Taking an address off the guest list stops new sign-ins, but a session that already exists goes on until it ends.
