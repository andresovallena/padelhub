# Learning with AI

Use AI to support implementation while retaining the ability to explain, debug, and change the system independently. Use the [project requirements](../../prd_PadelHub.md) to choose useful product behavior. The [original roadmap](roadmap.md) is an optional starting reference, not a fixed syllabus.

## Working agreement

- The learner runs commands and performs setup, exercises, and Git operations. The agent explains each step and reviews the results. Execution may be delegated explicitly for a particular task.
- Read-only inspection and requested documentation or file organization are allowed. A request to learn a topic does not delegate its execution.
- Keep standalone experiments in `padelhub-learning/`, beside the product repository. Build real product features inside `padelhub/`.
- Choose one observable behavior and one learning objective per change.
- Make a prediction before running an experiment or reading the full explanation. If context is missing, ask for a pointer or a small example first.
- Use official documentation for technology guarantees, source code for actual configuration, and an experiment for observed behavior.

## Planning each learning area

Revisit this agreement at the start of each area. Inspect the current project and identify the next useful behavior and the learner’s knowledge gaps. Create a short plan with a concrete outcome, one primary concept, a few steps, and an independent completion check. Keep it in the conversation unless the learner asks to save it.

Adapt the steps to observed understanding. On completion, choose the next area and create a fresh plan instead of expanding the original roadmap. Product needs and learning evidence determine the sequence. Always communicate in English.

## Feature workflow

| Step | Learner action | Agent support |
|---|---|---|
| Define | Write the normal case, an edge case, and the rule that must hold | Identify ambiguity and suggest a manageable scope |
| Trace | Follow the input through components and state changes | Point to actual files and symbols, distinguishing assumptions from evidence |
| Decide | Compare alternatives against the requirement | Challenge assumptions and suggest a focused experiment |
| Build | Implement or explicitly delegate a small change; review its diff | Explain the mechanism and provide verification commands |
| Investigate | Predict, run, observe, and vary one condition | Suggest a breakpoint or measurement before supplying a solution |
| Transfer | Make or diagnose a small variation independently | Review the attempt afterward |

At each boundary, identify what enters, what leaves, who owns the state, and what can fail. Investigate deeper when a prediction fails or the required guarantee remains unexplained.

## Debugging workflow

1. Reproduce the issue with a specific input, expected result, and actual result.
2. Locate the first point where execution differs from the prediction.
3. State a hypothesis and an observation that would disprove it.
4. Change one condition or inspect one boundary to distinguish possible causes.
5. Correct the cause and verify the original failure case. Add a regression test when it protects meaningful behavior.

When asking for help, share the hypothesis and observed output. Ask for a hint about what to inspect before requesting the full solution.

## PadelHub concurrency exercise

**Objective:** explain why two overlapping booking requests cannot both succeed on the same court.

**Setup:** coordinate independent requests for 18:00–19:30 and 19:00–20:00. Predict their possible execution order, then inspect both responses and the final database state. Also check adjacent intervals and different courts.

**Mechanism:** a PostgreSQL exclusion constraint on confirmed bookings protects the interval rule. Checking availability first does not prevent a race. A unique start time alone does not detect every overlap. The API maps an overlap conflict to HTTP 409 and handles unrelated failures separately.

**Cancellation variation:** a committed cancellation releases the court to everyone. Subscribers receive notifications and use the same booking operation as non-subscribers. Make a subscriber compete with a non-subscriber and verify that only one overlapping booking is confirmed.

**Independent change:** adjust the conflict response so the interface can refresh alternatives, then demonstrate that the database guarantee still holds.

## Decision notes

Record decisions that affect behavior, data integrity, or the cost of future changes. Keep each note short:

- Problem and required guarantee.
- Alternatives and the relevant tradeoff.
- Decision and supporting evidence.
- A requirement or observation that would justify reconsideration.

Create decision notes when an actual decision needs recording; avoid speculative documentation.

## Completion check

- [ ] Explain the complete request flow and ownership of state.
- [ ] Predict the response and stored state for a new case.
- [ ] Diagnose a failure using evidence.
- [ ] Make a small change independently and verify its effect.
- [ ] Defend the decision and explain when to reconsider it.

Revisit the flow after a few days before opening previous notes. Use any remaining gap as the next learning objective.

## Session prompt

> I am building [behavior] and learning [concept]. The normal case is [example], and the guarantee is [rule under failure]. Help me locate the relevant flow and ask for my prediction before explaining the outcome. Let me execute the commands. If I get stuck, suggest what to inspect first. Finish with a small independent variation and wait for my attempt before showing the solution.
