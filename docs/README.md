# PadelHub documentation

Use the PRD to establish product behavior and Learning with AI to guide every learning area. Create a short, adaptive plan for the current area in conversation; use the original roadmap only as a reference.

| Document | Purpose |
|---|---|
| [Product requirements](../prd_PadelHub.md) | Scope, business rules, API contract, and acceptance criteria |
| [Agent instructions](AGENTS.md) | Execution boundaries, repository organization, and agreed technical decisions |
| [Learning roadmap](learning/roadmap.md) | Initial examples of checkpoints and exercises; optional reference |
| [Learning with AI](learning/ai-learning-guide.md) | Practical collaboration, debugging, and independent verification |

## Layout

```text
padelhub/
├── prd_PadelHub.md
└── docs/
    ├── README.md
    ├── AGENTS.md
    └── learning/
        ├── roadmap.md
        └── ai-learning-guide.md

padelhub-learning/
└── exercises/
```

Product source will live alongside `docs/`; the planned Java application directory is `backend/`. Standalone learning experiments remain in the sibling directory.

## Starting a session

Load `docs/AGENTS.md` and the AI learning guide explicitly. Inspect current progress, then choose a useful behavior and create a short plan for that area. The learner runs commands unless a specific action is delegated.

## Maintaining documentation

Update the PRD when product behavior changes. Do not continually expand the original roadmap. Keep current area plans in conversation unless a saved plan is requested. Keep agent instructions limited to actionable working rules. Record substantial technical decisions when they arise, with their rationale and evidence.
