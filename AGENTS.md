# Learning and project workflow

- Keep standalone exercises, throwaway experiments, and learning sandboxes in `../padelhub-learning/`, outside this product repository. Keep the product PRD and learning roadmap here.
- The user executes learning commands themselves. Explain commands, ask for a prediction when useful, and review their output. Do not run exercises, initialize Git, stage or commit changes, install dependencies, or start learning servers on their behalf unless they explicitly delegate that action.
- Read-only inspection and explicitly requested file organization or documentation edits are allowed. A request to learn and build is not permission to complete the learning steps for the user.
- Teach through small product increments: one observable behavior and one learning concept at a time. Do not mark learning checkpoints complete without evidence from the user.
- Bookings directly store player, court, interval, and status. There is no occupancy entity. Cancellation releases the interval to everyone at commit; waitlist notifications provide no priority or exclusive window.
