# PadelHub learning and implementation roadmap

Build a working booking flow early, then deepen your understanding through changes and failure cases. Follow the checkpoints in order. The PRD defines the product requirements; this roadmap defines exercises and evidence that you understand the implementation.

Start coding after checkpoints 1–3. Aim to spend your first two or three focused sessions on those checkpoints, adjusting for your experience. This is a preparation timebox, not a promise about how quickly you should learn. If a foundation blocks you, practice that specific gap and continue. You do not need to finish a Java, Spring, SQL, or React course first.

## How to use each checkpoint

Check a box when you have produced its result. A learning checkpoint is complete when you can perform its completion check with your editor, tests, and documentation, without the agent supplying the reasoning. You can ask the agent for a review afterward.

Keep one working note with your scenarios, sketches, predictions, and unresolved questions. Paper is fine. Use one concept and one observable behavior per session, following your learning_with_ai.md contract.

Standalone exercises and experiments live in `../padelhub-learning/`, outside the product repository. The existing SQL and HTTP examples are in `../padelhub-learning/exercises/`. Keep product source, the PRD, and this roadmap in `padelhub`. You execute learning commands yourself; the agent explains them and reviews your output unless you explicitly delegate execution.

For a 90-minute session, try 10 minutes to choose a behavior and predict it, 55 minutes to build or investigate, 15 minutes to verify and explain, and 10 minutes for a small independent change and your next step. Adapt the split when setup or debugging takes longer.

## Checkpoint 1 Translate the PRD into examples

**Learn:** requirements analysis, acceptance scenarios, and invariants. An invariant is a rule that must remain true across operations, including failures and competing requests.

The exercise you remember from your lecture may have been scenario modeling or acceptance criteria. The useful move is to turn prose into situations with observable outcomes before choosing implementation details.

- [ ] Read the PRD and write one sentence describing the first release: what a player can accomplish from search through cancellation.
- [ ] Make two lists: first release and second release. Put waitlist subscriptions and cancellation notifications in the second list. Keep payments and the other explicitly deferred features outside both.
- [ ] Write five rules in plain English. Include overlapping confirmed bookings, valid booking times, ownership, repeated requests, and public availability immediately after cancellation.
- [ ] Write the six scenarios below using the template. Use a future date and the example club's opening hours.

Use this template:

```text
Scenario:
Given: existing data and relevant conditions
When: one action or a specified set of competing actions
Then: the visible response and the final stored state
Unclear requirement, if any:
```

One worked example:

```text
Scenario: Search immediately after an existing booking
Given: court 2 is booked from 18:00 to 19:30 on a future date
       and the club closes at 22:00
When: a player searches that date from 18:00 for 90 minutes
Then: court 2 at 19:30–21:00 is included
      court 2 at 19:00–20:30 is excluded
      no booking is created by the search
```

Write your own scenarios for a successful booking, overlapping booking attempts, adjacent bookings, cancellation without subscribers, another player's cancellation attempt, and retrying a booking after its response is lost. For the concurrent case, specify the number of successful bookings without assuming which player wins.

**Completion check:** choose one scenario and explain what a tester would observe and what must be true in the database. You should be able to do this without mentioning Spring or React.

**Why this matters at work:** these examples give product, engineering, and testing a concrete behavior to discuss. They also expose missing decisions before those decisions become code. The exact document format is less important than making the behavior testable. No particular employer's process is assumed here.

## Checkpoint 2 Sketch the domain and request flow

**Learn:** domain modeling, relationships, and responsibility boundaries. A domain model names the things the business cares about and how they relate. It does not have to be a class diagram or a finished database schema.

- [ ] Write a small card for player, court, club opening hours, and booking. For each, answer: what is it, what must we remember, and which rule involves it?
- [ ] Draw lines between related cards. Label whether one record can relate to one or many others. Explain each line aloud.
- [ ] Give booking its own court, start, end, player, and status attributes. Explain why a canceled booking stays in history but stops blocking the court. Preview the notification-only waitlist without adding a separate occupancy entity.
- [ ] Sketch a booking request through browser → controller → service → database → response. Beside each arrow, write what data crosses it.
- [ ] Mark where input is validated, where the player is identified, where the transaction begins and ends, and where overlapping writes are rejected. Treat this as an initial proposal to verify in code.

Example entity card:

```text
Court
Meaning: a physical playing court at the example club
Information: identifier and display name
Relationship: one court can have many bookings over time
Rule: confirmed bookings on this court cannot overlap
```

Your first sketch may need changes. That is expected. Do not try to design every column, class, or endpoint before running a request.

**Completion check:** trace one booking from the player's selection to persisted data. Identify the booking’s player, court, interval, and status, and explain how cancellation changes availability. Identify anything you are still assuming.

## Checkpoint 3 Practice the minimum foundations

**Learn:** the small amount of time arithmetic, Java, SQL, and HTTP needed to follow the first implementation.

- [ ] Draw 18:00–19:30 on a timeline. Predict whether 17:00–18:00, 18:30–19:30, 19:00–20:00, and 19:30–20:30 overlap it. Explain what [start, end) means.
- [ ] Write or inspect a tiny Java function for overlap and run those cases. Explain both comparisons in `a.start < b.end && b.start < a.end`.
- [ ] Explain the difference between the player's chosen local date/time, the club's time zone, and the instant stored in the database. Identify where conversion belongs.
- [ ] Using a small SQL example, create related court and booking records, query one court's records, and explain its primary and foreign keys. This can be done when PostgreSQL is set up in checkpoint 4 if setup is the only blocker.
- [ ] Inspect an HTTP request and response. Identify the method, URL, body, status code, and returned data.
- [ ] Use Git to inspect a diff and commit a small exercise or note. Keep credentials out of the repository.

**Completion check:** explain the overlap function, follow a basic SQL query, and describe how a browser gets data from an endpoint. If one is unclear, use a tiny exercise focused on that gap.

**Start implementation here.** You do not need expertise in transaction isolation, GiST internals, Spring Security, or React rendering before moving on.

## Checkpoint 4 Run one request through the system

**Learn:** Java project structure, Maven, Spring dependency injection, MVC, JDBC, configuration, and migrations through one concrete execution.

- [ ] Set up the PRD's backend stack and PostgreSQL, with a repeatable local start command.
- [ ] Add a Flyway migration and seed the fictional club and three courts.
- [ ] Implement a small read endpoint backed by the database. A temporary court-list endpoint is a useful learning slice, not an additional product requirement.
- [ ] Run the request from an HTTP client and inspect its response.
- [ ] Put a breakpoint or temporary diagnostic log at the controller, service, and database access boundary. Follow one execution.
- [ ] Start a minimal React page and display the data from the backend.
- [ ] Record the commands needed to start the system from a fresh checkout.

**Completion check:** independently add a harmless display field or change the sort order and show its effect in the browser. Explain every boundary touched.

**Working result:** the browser displays real data from PostgreSQL. This is your first runnable slice, before the booking workflow is complete.

## Checkpoint 5 Make availability correct

**Learn:** candidate generation, server validation, time conversion, SQL filtering, and focused testing.

- [ ] Implement the PRD's availability endpoint with date, earliest start, and duration inputs.
- [ ] Generate candidates on the hour and half hour, fully inside opening hours, and exclude overlaps with confirmed bookings on the same court.
- [ ] Validate allowed durations and relevant date/time inputs on the server. Use a controllable clock in time-dependent tests.
- [ ] Show search results in React with loading, empty, and error states.
- [ ] Test adjacency, overlap, a different court, the final valid start before closing, and invalid input. Verify time-zone conversion, including a date on the other side of a daylight-saving change.

**Completion check:** before running a search against known seed data, list the results you expect. Explain any mismatch and fix its cause.

**Working result:** PRD milestone 1. A player can search real availability, but cannot yet reserve it.

## Checkpoint 6 Protect booking writes and retries

**Learn:** transactions, race conditions, database constraints, error mapping, and idempotency.

- [ ] Draw an interleaving where two requests both read that a court is available before either writes.
- [ ] Add the exclusion constraint directly on confirmed bookings through Flyway. Use the interval example in learning_with_ai.md to explain why uniqueness on a start time alone is insufficient.
- [ ] Implement booking creation with server validation and one transaction covering the related writes.
- [ ] Translate an exclusion conflict into HTTP 409 while preserving the separate handling of unrelated persistence errors.
- [ ] Implement player-scoped idempotency keys and store the result atomically with the booking. Reject a reused key with different request content.
- [ ] Use PostgreSQL integration tests with independent connections and deliberate coordination to exercise overlapping attempts. Check both responses and final persisted state.
- [ ] Verify adjacent bookings, simultaneous bookings on different courts, rollback on failure, and retry after a committed booking's response is lost.

Authentication is completed in the next checkpoint. Any temporary player identity used here must be confined to local development or tests; it is not the authorization design.

**Completion check:** explain why a transaction alone does not automatically make a separate availability check safe. Retry a successful request and demonstrate that only one booking exists.

**Working result:** booking writes preserve the main invariant even when requests compete or repeat.

## Checkpoint 7 Finish the first release

**Learn:** authentication, authorization, session cookies, CSRF, frontend state, and recovery from conflicts.

- [ ] Add demo accounts and cookie-based sessions using Spring Security, with CSRF protection for mutations.
- [ ] Derive the player from the authenticated session and scope private reads and writes to that player.
- [ ] Implement My bookings and cancellation. Repeating cancellation must have no additional business effect.
- [ ] Connect search, confirmation, booking ID display, upcoming bookings, and cancellation in React.
- [ ] On a booking conflict, preserve the filters, explain the conflict, and refresh alternatives. Handle failed requests and out-of-order search responses.
- [ ] Verify cancellation makes the interval publicly available as soon as the transaction commits. Prove another player cannot cancel it or read private records through changed IDs.
- [ ] Run the two-player browser flow with Playwright and check the PRD's milestones 2 and 3.
- [ ] Put the relevant automated checks in GitHub Actions and document the demo startup procedure.

**Completion check:** demonstrate search → booking → conflict recovery → cancellation with two sessions. Then diagnose one deliberately introduced local bug without asking the agent for the answer.

**Working result:** the first complete release. Stop here for a usable booking demo before beginning the waitlist.

## Checkpoint 8 Model cancellation notifications

**Learn:** state transitions, transactional workflows, event history, and the difference between a notification and current availability.

- [ ] Extend your entity sketch with subscription and notification. A subscription links a player to an exact court interval; a notification links a recipient to the canceled booking that triggered it.
- [ ] Draw confirmed booking → canceled booking. At commit, the interval is available to all players. Any later successful booking creates a new record.
- [ ] Describe the cancellation transaction: change status once and create inbox notifications for active subscribers. Identify how concurrent cancellation attempts avoid duplicate effects.
- [ ] Add scenarios for no subscribers, several subscribers, a non-subscriber booking first, simultaneous subscriber and non-subscriber requests, a stale notification, and repeated cancellation.
- [ ] Explain why a notification is evidence that time became available, not a promise that it is still available. All players use the same booking endpoint and rules.

**Completion check:** trace a cancellation, a non-subscriber booking the interval, and a subscriber opening the earlier notification afterward. Explain each response and the final booking records.

## Checkpoint 9 Implement and verify the waitlist

**Learn:** atomic cancellation, repeatable operations, database uniqueness, persistent notifications, and polling.

- [ ] Implement exact-interval subscriptions and uniqueness for active subscriptions. Support unsubscribe and stop treating subscriptions as active once their interval starts.
- [ ] In one transaction, transition the booking to canceled and create one notification per active subscriber. Coordinate competing cancellations on the booking row; enforce notification uniqueness by canceled booking and recipient.
- [ ] Link notifications to the normal booking confirmation flow. Recheck availability and handle a conflict at submission without treating subscription status as booking permission.
- [ ] Add the notification inbox, polling, stale-notification feedback, and unsubscribe controls. No offer acceptance or reserved notification window is needed.
- [ ] Test a subscriber competing with a non-subscriber, a non-subscriber booking before notifications are read, repeated and concurrent cancellation, rollback if notification persistence fails, and a notification opened after the interval starts. Check database state as well as responses.
- [ ] Verify subscriptions remain active until explicit unsubscribe or the interval starts, and that cancellation of a later booking for the same interval can generate a fresh notification.

**Completion check:** demonstrate all of PRD milestone 4. Explain how cancellation coordination prevents duplicate notifications and how the booking exclusion constraint protects all players equally.

**Working result:** both requested releases work with local demo accounts and no external notification provider. Cancellation releases court time immediately at commit; notification polling does not control access to it.

## Checkpoint 10 Consolidate and prepare interview evidence

**Learn:** diagnosis, technical tradeoffs, reproducibility, and explaining evidence.

- [ ] Reproduce the demo from a fresh checkout and document any missing setup.
- [ ] Write a short decision note comparing interval exclusion with discrete slots. Include the requirement, alternatives, chosen tradeoff, evidence, and what would make you revisit it.
- [ ] Write a second note on a decision you investigated yourself, such as the transaction boundary or persistent inbox polling.
- [ ] Choose one failure you diagnosed and record the symptom, initial hypothesis, discriminating experiment, root cause, and verification.
- [ ] Prepare a brief demo with two sessions, a readable migration, and a repeatable concurrency test.
- [ ] Only make latency claims after recording the dataset, load, environment, and measurement method.
- [ ] One or two days later, reconstruct a request flow from memory before checking your notes. The following week, make a new small change without agent guidance.

**Completion check:** explain one design decision in a minute, then support it with the actual code, test, or observed execution when asked.

## Further learning after the working releases

Choose a concrete question that interests you rather than starting all of these at once.

| Topic | Practical investigation | Start when |
|---|---|---|
| Isolation and locking | Change a controlled concurrent experiment and compare visibility, waiting, and outcomes | Booking concurrency tests work |
| Query plans and indexes | Generate a documented larger dataset and inspect the availability query plan | Correct availability is established |
| Time modeling | Try another club zone and investigate ambiguous or nonexistent local times if opening hours include them | Existing time handling is tested |
| Accessibility | Navigate the full booking flow by keyboard and inspect focus and error announcements | The first browser flow works |
| Observability | Trace a failed request across application logs and database activity | You can reproduce a failure |
| External notifications | Explore how to deliver email reliably after a committed cancellation, including retries and duplicate delivery | The persistent inbox works |
| Deployment and recovery | Deploy a demo, run migrations, and practice restoring a test database backup | Local setup and CI are reproducible |
| Product extensions | Revisit assumptions for multiple clubs or payments and identify which guarantees change | Both scoped releases are complete |

## Your next session

- [ ] Begin checkpoint 4 by checking your development tools yourself: `java -version`, `javac -version`, and `docker --version`. Share the output before installing or changing anything.
- [ ] Create the Spring Boot backend with guidance, inspect its generated structure, and start it yourself. Use the PRD's Java 21 and Maven stack; a Maven wrapper can provide the project build command.
- [ ] Implement a first product endpoint that returns court data. A temporary static response can teach routing and JSON before connecting it to PostgreSQL; do not count that as completion of checkpoint 4.
- [ ] Send a request with curl, identify the response, and trace the request into your Java controller.
- [ ] Connect the endpoint to PostgreSQL through JDBC and a Flyway migration, then add the minimal React view described in checkpoint 4.

Keep any unfinished foundation exercises available as targeted practice; do not assume they are complete. The next product goal is one understood browser-to-database flow. Add availability and booking behavior in the subsequent checkpoints.
