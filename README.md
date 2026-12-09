# Agentic Software Engineering: two lectures

Slides and demo material for two lectures of 90 minutes on how agents enter the software
development lifecycle. The examples use Claude Code and a small Java project.

| | Slides | Demo |
|---|---|---|
| Lecture 1, "The Agent: Prompt, Context, Harness" | `slides/lecture-1.pdf` | The same task, four times |
| Lecture 2, "The System: Loops, Factories, Lifecycle" | `slides/lecture-2.pdf` | From a need to a pull request |

## What you need

- JDK 25 or later and Maven
- Claude Code, and the `gh` CLI for demo 2
- To build the slides: `marp` (Marp CLI) and PlantUML

## The demo project

`demo/` is a small library loan service with a hexagonal architecture and some legacy code on
purpose. `demo/gate.sh` runs the sensors: format (Spotless), tests and architecture rules (JUnit,
ArchUnit with frozen legacy violations), lint (PMD), CRAP score (threshold 8, a demo value) and
mutation testing (PIT, threshold 100%, a demo value).

    cd demo && ./gate.sh

## Demo 1: the same task, four times

The task is in `scripts/demo1-task.txt`. Each starting state is a branch.

| | No sensors | Sensors |
|---|---|---|
| **No guides** | `run-1-prompt` | `run-x-sensors-only` |
| **Guides** | `run-2-context` | `run-3-harness` |

    scripts/demo1.sh 1          # or 2, x, 3: starts one isolated session in a new worktree
    scripts/judge.sh <worktree> # applies the sensors of run 3 to any result, one by one

`HEADLESS=1 scripts/demo1.sh 2` runs without the interactive screen and writes a log. The results
of our rehearsal are the branches `result-run-1`, `result-run-2`, `result-run-x`, `result-run-3`:
use them if a live run does not behave. The tag `clean-baseline` is an earlier version of the demo
project without legacy code.

## Demo 2: from a need to a pull request

    scripts/demo2.sh

It starts from the branch `demo-2-start`, which adds the skills and a workflow script
(`demo/.claude/workflows/implement-tickets.js`). The steps are in the header of the script. Our
rehearsal produced issues #1 to #5 and pull request #6 of this repository (branch `rehearsal-d2`).
The workflow pushes a branch and opens a pull request in the repository of your `origin` remote:
use your own fork.

## Isolation

The demo scripts start Claude Code without your personal configuration (user `CLAUDE.md`, plugins,
skills, hooks, MCP servers), so that only the files in the repository change the result. They make
the worktrees in a sibling folder, `../<repository>-runs`.

## Build the slides

    marp --no-stdin --theme-set slides/themes --allow-local-files --pdf slides/lecture-1.md </dev/null

The QR code on the last slide of each lecture points to this repository. To make it again:

    npx qrcode -t svg -e Q -q 4 -d 1d1d1dff -l ffffffff -o slides/assets/repo-qr.svg https://github.com/rcardin/agent-eng-workshop

## Licenses and credits

- Code, scripts and the demo project: MIT License, see `LICENSE`.
- Slides: CC BY 4.0, see `slides/LICENSE.md`.
- The skills in `demo/.claude/skills/` on the branch `demo-2-start` are copied without changes
  from [mattpocock/skills](https://github.com/mattpocock/skills), MIT License, copyright Matt Pocock.
- The slide theme uses the colours of the website of the University of Padua, [unipd.it](https://www.unipd.it).
- The sources of each claim are in the bibliography slides of each lecture.
