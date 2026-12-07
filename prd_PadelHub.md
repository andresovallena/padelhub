# PadelHub · Court Search and Booking

**Product requirements document · Implementation proposal**

## Expected outcome

A player searches for “Thursday after 18:00, 90 minutes,” compares courts, and confirms a booking from their phone. If someone else books part of that time, the player keeps their filters and sees alternatives. A second release adds an opt-in waitlist. When the time slot becomes available, subscribed players receive a notification linking to the normal booking flow. The court becomes available to everyone as soon as cancellation commits; the first successful booking secures it, whether or not that player subscribed.

The product can be evaluated using a fictional club, three courts, and demo accounts. For the first version, the club opens from 08:00 to 22:00 in Europe/Berlin, start times fall on the hour or half hour, and valid durations are 60, 90, and 120 minutes. These are parameters for the example club.

## What the player sees

| Screen | Required behavior |
|---|---|
| Search | Choose a date, earliest start time, and duration. Show the court, start, and end in local time, sorted by start time and court. Each result must fit entirely within opening hours. |
| Confirm | Show the full time slot. After confirmation, display the booking ID. If the slot has already been taken, explain the conflict and repeat the search with the same filters. |
| My bookings | View upcoming bookings, cancel their own bookings, and make the time slot immediately available to everyone once cancellation commits. |
| Waitlist | Explicitly select an occupied time slot, view the active subscription, and be able to leave. The results screen can also display occupied time slots for this purpose. |
| Notifications | Show the court, date, interval, and a Book button leading to normal booking confirmation. Recheck current availability; if someone has already booked it, explain the conflict and show alternatives. A notification is not a guarantee of availability. |

## Booking and availability

Store the interval as [start, end). This makes a booking ending at 19:30 compatible with another starting at 19:30. Validate duration, start-time alignment, a future date and time, and opening hours on the server. Persist instants using a timestamp-with-time-zone type and convert to the club’s time zone when constructing options. Search generates candidates in 30-minute steps and discards those that overlap a confirmed booking. An availability read never guarantees a future booking.

PostgreSQL enforces the final rule directly on the booking table. A booking stores player, court, start, end, and status. Using btree_gist, create a GiST exclusion constraint combining court equality and overlap of tstzrange(start, end, '[)') for rows whose status is CONFIRMED. Canceled bookings remain in history but do not block time. An exclusion conflict produces HTTP 409. The same protection covers every booking path and supports multiple server instances. Intervals avoid having to change the model if the club changes the spacing between start times. There is no separate occupancy entity.

## Second release · Waitlist notifications

**Chosen policy.** A subscription corresponds to one court and an exact interval. When a booking for that interval is canceled, notify active subscribers that it has become available. Cancellation releases the interval to everyone as soon as its transaction commits, regardless of subscriptions or whether notifications have been read. Subscriptions grant neither priority nor an exclusive booking window. Keep subscriptions active for later cancellations unless the player explicitly unsubscribes or the interval starts.

1. In one transaction, change the booking from CONFIRMED to CANCELED and create a persistent inbox notification for each active subscriber to that exact court interval. Serialize repeated cancellation attempts on the booking row, and create notifications only for the actual state transition. Apply uniqueness per active player-and-interval subscription and per canceled booking and notification recipient. A new booking canceled later can generate a new notification for the same interval.
2. A notification links to the normal booking confirmation flow. Subscribers and players who never subscribed use the same POST /bookings operation, validation, idempotency behavior, and database overlap protection. A successful new booking creates a new booking record; the canceled booking remains in history.
3. Notification content describes a past availability event, not a reserved opportunity. Recheck availability when the player follows the link, and still handle HTTP 409 at confirmation if another request wins. A stale notification shows that the interval is unavailable and offers alternatives. After the interval starts, the normal future-time validation prevents booking it. There are no offers, acceptance endpoints, or offer-expiry jobs.
4. A persistent inbox with periodic refresh is the initial channel. The flow works with local demo accounts and no external providers. Polling delays do not delay public availability. Email would be a later extension.

## API contract and data

| Operation | Result |
|---|---|
| GET /availability?date=…&from=…&minutes=90 | 200 with candidates, or an empty list. |
| POST /bookings | 201 with the booking. An idempotency key scoped to the player allows retrying a request after a timeout. The same key with different content returns 409. |
| GET /me/bookings · DELETE /bookings/{id} | List or cancel bookings. Canceling twice does not generate duplicate notifications or change availability again. |
| POST /waitlist · DELETE /waitlist/{id} | Subscribe or unsubscribe for an exact time slot. A duplicate subscription request returns the active subscription. |
| GET /me/notifications | Retrieve the authenticated player’s notifications. Booking from a notification uses POST /bookings; an overlapping confirmed booking returns 409. |

Main entities: player, court, club opening hours, booking, subscription, and notification. Each booking belongs to one player and one court and stores its own interval. Each subscription identifies a player and an exact court interval. Each notification identifies its recipient and the canceled booking that triggered it. Use cookie-based sessions and CSRF protection through Spring Security. Every private read or modification is scoped to the authenticated player. Save the result of an idempotent request together with the write in the same transaction.

## Stack and scope

Java 21, Spring Boot MVC, Spring JDBC, and PostgreSQL make SQL and transaction decisions explicit. Flyway versions the constraint and migrations. React with TypeScript supports the search, conflict, and notification flows. Maven, JUnit, and Testcontainers run tests against real PostgreSQL. Playwright covers the two-player journey; Docker Compose starts the application and database; GitHub Actions runs tests on every change. One backend and one database are sufficient for both releases. Payments, multi-club management, rankings, and external messaging are deferred to a later version.

## Acceptance tests and delivery order

| Milestone | The release is accepted when… |
|---|---|
| 1 · Intervals and availability | With court 2 occupied from 18:00 to 19:30, a 90-minute search offers 19:30 if enough time remains before closing. A booking on court 1 does not change the results for court 2. |
| 2 · Booking and cancellation | Concurrent requests from independent connections for 18:00–19:30 and 19:00–20:00 on the same court leave exactly one confirmed booking. If the first wins, 19:30–20:30 can be booked. After cancellation, availability returns for everyone, with or without subscribers. |
| 3 · Complete flow | Two browsers see the same result; the player who loses keeps their filters, sees the reason, and can book an alternative. Another player cannot cancel the winning booking. |
| 4 · Waitlist notifications | Three subscribed accounts each receive one notification after a cancellation. The interval is immediately available to a player who never subscribed. A subscriber and a non-subscriber booking concurrently leave exactly one confirmed booking. Retrying the winner’s request with its idempotency key returns the same ID. Repeating cancellation creates no duplicate notifications. A stale notification cannot bypass overlap or future-time validation. A later cancellation of a new booking for the same interval can generate new notifications. |

**Interview evidence.** A demo with two sessions, a readable SQL migration, a repeatable concurrency test, and a written decision comparing intervals with discrete time blocks. Measure latency only with a documented dataset and load scenario.

[PostgreSQL technical reference on ranges and exclusion constraints](https://www.postgresql.org/docs/current/rangetypes.html)
