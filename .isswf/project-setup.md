# Project setup

Status: **partial** (2026-12-24). Setup decisions are settled; CI, checks and stack-dependent choices are pending because the project has no code yet.

## Tracking and delivery

- Tracking: `github`, repository `iseoane/adios-llamadas-molestas` (public), remote `origin`.
- Integration base: `main`. Work happens on feature branches or `initiative/<id>` and reaches `main` through a pull request.
- State directory: `.isswf/`. It is tracked in Git and is public with the repository: never record credentials, personal data or private host paths here.

Remote actions granted by the operator on 2026-12-24, for work the operator starts:

- Push feature branches and create or update pull requests: granted.
- Merge an initiative the operator started into `main`, only on green CI: granted.
- Read, create and edit issues and labels: granted.
- Records-only direct push: granted

Anything else is denied, including release, deployment, auto-merge and any other direct push to `main`. This record alone starts no work.

## Host, models and limits

- Host: Claude Code (2.1.354 observed). Pi is not configured for this project.
- Preset accepted by the operator on 2026-12-24. Role selections are applied in `.isswf/dispatch-selection.json`, which is their only editable source.
- Coordinator: `opus` / `low` is an approved preference, not an applied setting. The operator selects it in the session with `/model` and `/effort`.
- Review allowance per functional unit: at most three review rounds and two correction cycles, as a ceiling.
- Each assignment records its own finite actor, time and cost budget before dispatch. This setup authorizes no paid usage.
- Roles are conditional; there is no mandatory pipeline.

## Writing workspace

- Policy: a separate worktree per writing assignment. Read-only actors need none.
- Location: configured in the local Git key `isswf.worktreeRoot`, in each clone. The directory is created with the first authorized worktree.
- Binding: `isswf dispatch` passes the assigned checkout to acpx as `--cwd` and as the process working directory (read in the isSWF 1.14.0 source). Not observed live in this project; verify it at the first writer dispatch.

## Delegation readiness

- isSWF 1.14.0, source checkpoint `c521e76bdf36ee506a627c0b3756e218607d6b3d`.
- Pinned acpx 0.27.4 and claude-agent-acp 0.119.2 are installed, and the prefix files match the release copies.
- No model call was made during setup, so model availability, quota and a real dispatch are unverified.

## Memory and code index

- Engram: wired and used. Project identity `adios-llamadas-molestas`, source `.engram/config.json`, approved by the operator on 2026-12-24.
- Codegraph: wired. The operator approved initialisation on 2026-12-24; the index is local to the primary checkout and starts with no code.

## Pending

- Product scope and technology stack: operator decision.
- CI workflow on pull requests. Without it an initiative cannot be merged or closed in the default flow.
- `.isswf/verification.json`, its approved digest and the check rule in `AGENTS.md`: propose them when lint, tests and build exist.
- Where the initiative close suite runs: locally or as a manually dispatched CI workflow.
- `.isswf/visual-surfaces.json` and `.isswf/project-guards.json` (CI paths, `lockedInstalls`): ask when the stack is chosen.
