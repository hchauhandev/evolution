# 0003 - Free hosting on Render and Neon

Decided 26 Dec 2026, in chunk 3.

## Situation

The app should be online early, so that problems which appear only online show up early too.
Until it is complete it has one user, so nothing may be spent on it and no card may be given to a host.

## Options

1. Google Cloud Run, with the database on Neon.
2. Render, with the database on Neon.
3. Stay on the developer's computer until launch.

## Choice

Option 2, with both services in Singapore.
Neither asked for a card.
Without one, Render pauses the app when the main free limits are used up, instead of charging.

Cloud Run would wake the app much faster, but it needs a card, and a spending limit there does not act at once.
Neon has no region in Mumbai, and the app belongs beside its database, because one page can need several trips to it.

The host is described in `render.yaml`, and the app travels as a container image.
Moving to another host later means describing that host and entering the secrets there; the image and the database stay the same.

## Making the slow start bearable

Render's free plan gives the app a tenth of a processor.
Under that limit, on the developer's computer, it needed 285 seconds to start on Java 17.
The image therefore runs Java 25 and prepares a start-up cache while it is built, which brought this down to between 39 and 77 seconds.

## Cost

The app sleeps after 15 minutes without a visit, and the next visitor waits about 40 seconds for it to wake.
Some of those visits get an error first and have to be repeated.
The app's address carries Render's name.
The choice is looked at again when the app is complete and used every day.
