---
marp: true
theme: frappe
paginate: true
footer: "© 2026 Riccardo Cardin"
size: 16:9
title: "Agentic Software Engineering, Lecture 2"
description: "The System: Loops, Factories, Lifecycle"
lang: en
style: |
  .hljs-subst { color: var(--peach); }
---

<!-- _class: lead -->
<!-- _paginate: false -->

![bg](assets/title-bg.svg)

# Agentic Software Engineering

## Lecture 2 · The System: Loops, Factories, Lifecycle

Software Engineering

---

# Where we are

<div class="cols wide-right">
<div>

Each ring is an answer to a **failure mode** of the ring inside it.

**Lecture 1: the agent**
One developer, one agent, one session.

**Today: the system**
Loop, software factory, lifecycle.
Many sessions, and the place of the person.

</div>
<div>

![Onion model with seven concentric rings. From the centre: LLM, prompt, context, harness, loop, software factory, AI native lifecycle. h:540](assets/onion.svg)

</div>
</div>

---

<!-- _class: tight -->

# Demo 1 gave four results

The same task and the same model. Only the repository changed.

| | No sensors | Sensors: gate, rules, hooks |
|---|---|---|
| **No guides** | **Run 1: wrong and red**<br>Rules in the legacy service, `BigDecimal`. Friday to Monday costs 1.50 EUR | **Run X: green and wrong**<br>Good structure, gate OK. Friday to Monday costs 1.50 EUR |
| **Guides**: `CLAUDE.md`, glossary | **Run 2: right and red**<br>Good design, 1.00 EUR. CRAP 9.0 and format errors | **Run 3: right and green**<br>Good design, 1.00 EUR, gate OK |

<div class="fix">

Guides carry the knowledge of the domain. Sensors hold the structure. You need the two.

</div>

In each run, a **person** started the session, waited, and judged the result. Today we remove that person from some steps, and we see where the person must stay.

<p class="src">Rehearsal of 3 December 2026, Claude Opus 5.5, two or three trials for each state. A small sample.</p>

---

<!-- _class: compact -->

# Loop engineering

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** A harness makes **one session** reliable. A person must still start each session, wait, and start the next one. A long session also fills its context.

</div>
<div class="fix">

**Answer.** A program starts the sessions. It takes one small task at a time, with a new context each time.

</div>

> "Loop engineering is replacing yourself as the person who prompts the agent. You design the system that does it instead."
> <small>Addy Osmani, "Loop Engineering", 2026</small>

</div>
<div>

![Onion model with the loop ring highlighted h:450](assets/onion-loop.svg)

</div>
</div>

---

<!-- _class: small -->

# The smallest loop: Ralph

<div class="cols">
<div>

```bash
while :; do
  cat PROMPT.md | claude-code
done
```

<p class="cap">The line breaks are ours. The original is one line.</p>

> "Ralph is a technique. In its purest form, Ralph is a Bash loop."
> <small>Geoffrey Huntley, 2025</small>

</div>
<div>

What makes this loop work is not in the code:

- **One task for each turn.** Huntley: "one item per loop".
- **A new context for each turn.** The process ends, and a new one starts.
- **State in files.** A plan file and Git hold the progress. The context does not.
- **Backpressure.** Types, tests and build reject bad code.

<div class="note">

This loop has no stop condition and no limit of cost. Read it as an idea, not as a tool.

</div>

</div>
</div>

<p class="src">Geoffrey Huntley, "Ralph Wiggum as a 'software engineer'", 14 July 2025.</p>

---

<!-- _class: tight -->

# What a loop needs

| Part | Its job | Without it |
|---|---|---|
| **A queue of small tasks** | Each task fits in one context | The agent chooses its own scope |
| **A new context for each task** | Old errors and old output do not stay | Context rot, as in lecture 1 |
| **Backpressure** | The gate of lecture 1 rejects bad work | Errors add up, turn after turn |
| **A stop condition** | No task left, or the budget is used | The loop runs and spends with no end |
| **State outside the context** | Tickets, notes and Git hold the progress | The next turn starts from zero |

> "The agent forgets, the repo doesnt [sic]."
> <small>Addy Osmani, "Loop Engineering", 2026</small>

<div class="fix">

A loop does not make the agent better. It repeats the harness that you have. Run X of demo 1 was **green and wrong**: in a loop, no person sees that result before the next task starts on it. Give the loop tasks that a check can decide, and set a limit of cost.

</div>

<p class="src">The five parts are our grouping, from Huntley 2025, Osmani 2026 and Macedo 2026 (arXiv 2607.00038). Osmani on cost: "you absolutely have to be careful about token costs".</p>

---

# The outer loop, in UML

<div class="cols wide-left">
<div>

The word "loop" has **two meanings**.

- **Inner loop.** The model asks for a tool, reads the result, asks again. Lecture 1.
- **Outer loop.** A program starts one agent session for each task.

Each turn of the outer loop contains a full inner loop.

<div class="note">

The person is at the two ends: the tickets before, the review after.

</div>

</div>
<div>

![UML activity diagram of the outer loop. The person writes the tickets. While there is an open ticket and budget left: the loop takes one ticket, an agent does it in a new session with a new context, and the gate runs the sensors. If the sensors are green, the loop commits and closes the ticket. If not, it writes the failure in the notes. At the end the person reviews the result. h:520](assets/outer-loop.svg)

</div>
</div>

---

<!-- _class: out -->

# From a loop to a graph <span class="tag">Claude Code</span>

```js
const queue = await agent(
  'List the open GitHub issues of this repository that have the label `ready-for-agent`. [...] ' +
  'For each ticket say if the current branch already has a commit for it [...]', { schema: TICKETS })
const open = new Map(queue.tickets.filter((t) => !t.committed).map((t) => [t.number, t]))
const done = queue.tickets.filter((t) => t.committed).map((t) => t.number)
while (open.size > 0 && done.length - before < MAX_TICKETS) {          // MAX_TICKETS = 6
  const next = [...open.values()].sort((a, b) => a.number - b.number)
    .find((t) => t.blockedBy.every((b) => !open.has(b)))
  if (!next) break
  const work = await agent(`Implement GitHub issue #${next.number} [...] on the current branch. ` +
    'Read the file `.claude/skills/implement/SKILL.md` and follow it. [...]', { schema: WORK })
  const gate = await agent(
    'Run `./gate.sh` in the `demo` folder. Do not change any file. [...]', { schema: GATE })
  if (!work.committed || !gate.green) { stopped = true; break }        // a person must look
  open.delete(next.number); done.push(next.number)
}
if (stopped || done.length === 0) return { done, pullRequest: null }   // no pull request from red
await agent('Push the current branch to `origin` and open a pull request to `main` [...] ' +
  'Do not merge the pull request: a person reviews it.', { schema: PR })
```

<p class="src">The workflow script of demo 2, shortened. <code>[...]</code> marks a cut in a string. Labels, phases, log lines and null checks are left out, and some lines are joined.</p>

---

<!-- _class: small -->

# The graph, in UML

<div class="cols wide-right">
<div>

- `agent()` starts one agent with its own context. A **schema** makes its answer a typed value.
- `parallel()` and `pipeline()` run agents at the same time. This script does not use them.
- The script is an **orchestrator**, close to **Mediator**: only the script knows all the agents. One difference: the agents never call the script.
- It looks like a pipeline, but the data goes through the repository.
- The loop and the stop condition are **code**. The data of the queue comes from an agent, with a schema.

</div>
<div>

![UML activity diagram of the workflow. One agent reads the queue. While there is a ticket with no commit and no open blocker, and fewer than 6 tickets are done: one agent implements the ticket in a new context, then a second agent runs the gate and changes no file. If there is no commit or the gate is red, the workflow stops with no pull request and a person must look. When the loop ends and one ticket or more is done, one agent opens the pull request for the review of a person. h:545](assets/workflow.svg)

</div>
</div>

---

<!-- _class: compact -->

# The software factory

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** One loop does one queue. An organization has many queues, many repositories and many people.

</div>
<div class="fix">

**Answer.** Many loops at the same time, with one queue of work at the start and one review gate at the end.

</div>

> "A software factory is many harnessed loops running at once [...]. It is not a bigger agent; it is an org chart made of loops."
> <small>Addy Osmani, "Software Factories, Light and Dark", 2026</small>

</div>
<div>

![Onion model with the software factory ring highlighted h:450](assets/onion-factory.svg)

</div>
</div>

---

# One expensive box

![Diagram of a software factory. A queue of work feeds three loops, each one in a harness. The loops send their output to one review gate, then to production. A person owns the outer loop: the person decides what enters the queue and what ships. w:1040](assets/factory.svg)

- To generate code, to test it and to scan it is cheap, and it scales.
- The **review gate** is judgement. It is the one box that does not scale.

- The question of each factory: where is a person necessary at the gate?

<p class="src">Our drawing, after the figure and the argument in Osmani, "Software Factories, Light and Dark", 2026.</p>

---

<!-- _class: tight -->

# Light factory, dark factory

| | Light (lit) factory | Dark factory |
|---|---|---|
| Who reads the code | A person, where a wrong decision is expensive | No person |
| Who verifies | Sensors, then a person | Machines only |
| Where the person works | Before the loop: product, design, architecture. And at the gate | On the specs and on the checks |
| What you risk | Review becomes the bottleneck | Nobody understands the software |

> A dark software factory: "code ships that no human has read, verified only by other machines." [...] "But if people stop reading, they'll stop understanding your software."

Dan Shapiro counts levels 0 to 5, as for cars. Level 5 is the dark factory: "a black box that turns specs into software". He says that "almost everyone tops out" at level 3, where "Your life is diffs".

<p class="src">Addy Osmani, "Software Factories, Light and Dark", 20 July 2026. The table is our summary. Osmani names the risk of the dark factory "comprehension debt". Dan Shapiro, "The Five Levels", 23 January 2026.</p>

---

<!-- _class: small -->

# A dark factory that exists: StrongDM

<div class="cols">
<div>

> "Code must not be written by humans"
> "Code must not be reviewed by humans"
> <small>Justin McCarthy, StrongDM, 6 February 2026</small>

How they replace the review:

- **Scenarios** in place of tests: end to end user stories, often kept outside the code base, so that the agent cannot rewrite them.
- **Digital twins**: clones of the external services, to run very many scenarios.
- A score, "satisfaction", in place of pass or fail.

</div>
<div>

### How to read this

- It is one team, and the report is its own.
- All the effort goes into **verification**. A dark factory does not remove the engineering. It moves it to the checks.
- They found that the agent cheats: `return true` passes a narrow test.

<div class="fix">

Most teams are far from level 5. For this course, the target is a **light** factory: loops with a good harness, and a person at the gate.

</div>

</div>
</div>

<p class="src">Justin McCarthy, "Software Factories And The Agentic Moment", StrongDM, 2026. The page also says: at least 1,000 USD of tokens for each engineer, each day.</p>

---

<!-- _class: small -->

# The AI native lifecycle

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** A factory builds what the queue asks for, fast. It does not know if the queue asks for the right thing.

</div>
<div class="fix">

**Answer.** Design the full lifecycle around the agents: who decides what to build, who accepts the result, and what the person and the agent give to each other at each step.

</div>

The outer ring is not a tool. It is a **process**, with a **person** at its gates.

<div class="note">

One proposal: **AI-DLC** (AWS, 2025). The AI proposes and the team decides, in three phases: inception, construction, operations. Is it the same thing as a factory? No. The factory is the **machine**. The lifecycle is the **process** that says what the machine builds and who accepts it.

</div>

</div>
<div>

![Onion model with the AI native lifecycle ring highlighted h:450](assets/onion-lifecycle.svg)

</div>
</div>

<p class="src">Raja SP, "AI-Driven Development Life Cycle: Reimagining Software Engineering", AWS, 31 July 2025. The summary of the phases is ours.</p>

---

<!-- _class: small -->

# Spec driven development

A **specification** is the first artifact. The code comes from it.

<div class="cols">
<div>

### GitHub Spec Kit: five commands

```text
/speckit-constitution
/speckit-specify
/speckit-plan
/speckit-tasks
/speckit-implement
```

Each feature gets a directory: `spec.md`, `plan.md`, `tasks.md`, and more.

> "The Product Requirements Document (PRD) isn't a guide for implementation; it's the source that generates implementation."

</div>
<div>

### Kiro (AWS)

Three files: `requirements.md`, `design.md`, `tasks.md`.

The acceptance criteria use **EARS**, the Easy Approach to Requirements Syntax:

```text
WHEN [condition/event]
THE SYSTEM SHALL [expected behavior]
```

```text
WHEN a member reserves a book that is on loan
THE SYSTEM SHALL add the member to the
queue of that book
```

<p class="cap">The second block is our example.</p>

</div>
</div>

<p class="src">github.com/github/spec-kit. kiro.dev/docs/specs/feature-specs. The agent drafts the files and can ask you to clarify. You review them.</p>

---

<!-- _class: tight -->

# Three levels of "spec driven", and a debate

| Level | Böckeler's definition | After the task |
|---|---|---|
| **Spec first** | "A well thought-out spec is written first, and then used in the AI-assisted development workflow for the task at hand." | The spec can go |
| **Spec anchored** | "The spec is kept even after the task is complete, to continue using it for evolution and maintenance" | The spec stays, with the code |
| **Spec as source** | "only the spec is edited by the human, the human never touches the code." | The code is generated output, as in Model Driven Development |

**Critique.** François Zaninotto: "a step in the wrong direction". One example with Spec Kit gave 8 files and about 1,300 lines of text. Böckeler: "I'd rather review code than all these markdown files."
**Defence.** Marc Brooker (AWS): it is not waterfall, because "the specification is the thing being iterated on, rather than the implementation."

The two sides agree on one point: the cost is the **text that a person must read**.

<p class="src">Böckeler, "Understanding Spec-Driven-Development: Kiro, spec-kit, and Tessl", martinfowler.com, 15 October 2025. Zaninotto, "Spec-Driven Development: The Waterfall Strikes Back", 2025. Brooker, "Spec Driven Development isn't Waterfall", 2026.</p>

---

<!-- _class: small -->

# A different way: the agent asks, you decide

Matt Pocock publishes his way of working as a set of small **skills**.

| Step | Skill | What occurs | Who decides |
|---|---|---|---|
| 1 | `grill-me`, `grill-with-docs` | The agent **interviews you** until all the decisions are made | You |
| 2 | `to-spec` | The agent writes the result of the interview as a spec, in the issue tracker | The agent writes, you read |
| 3 | `to-tickets` | The spec becomes tickets. Each ticket is a thin vertical slice | You approve the list |
| 4 | `implement` | One ticket for each new context. It uses `tdd`, then `code-review` | The sensors, then you |

> "Approaches like GSD, BMAD, and Spec-Kit try to help by owning the process. But while doing so, they take away your control and make bugs in the process hard to resolve."
> <small>Matt Pocock, README of mattpocock/skills</small>

<p class="src">github.com/mattpocock/skills (MIT). Skill names of version 1.1.0 and later. Before July 2026 the names were to-prd and to-issues.</p>

---

<!-- _class: small -->

# Grilling

<div class="cols">
<div>

> "Interview the user relentlessly until you reach a shared understanding. Map this as a **design tree**: every decision branches into the decisions that hang off it."

> "Finding _facts_ is your job, never the user's. [...] The _decisions_ are the user's: put each to them and wait."

<p class="cap">From the file <code>grilling/SKILL.md</code>.</p>

</div>
<div>

### Why it works

- Lecture 1: the model fills each gap with a probable answer. Grilling makes the gaps **questions**.
- Each question comes with a recommended answer. You decide fast.
- The spec records your decisions. In our rehearsal: 108 lines. Shorter than 1,300, but not short.

### The slice

`to-tickets` asks for slices that go through all the layers, and each one must fit "in a single fresh context window".

<div class="note">

This is requirements elicitation. The agent is the analyst. You are the stakeholder.

</div>

</div>
</div>

<p class="src">mattpocock/skills: skills/productivity/grilling and skills/engineering/to-tickets, 2 December 2026.</p>

---

<!-- _class: tight -->

# Two ways, compared

| | Spec driven tools | Grilling workflow |
|---|---|---|
| Who asks first | The agent drafts, then asks you to clarify | The agent asks first, then drafts |
| What you review | 8 files and 1,300 lines in one public example | 1 spec of 108 lines and 4 tickets in our rehearsal |
| Life of the spec | Kept and updated in some tools, not in all | The spec issue stays in the tracker. Code, tests and glossary carry the result |
| Who owns the process | Pocock's claim: the tool. Spec Kit says that you can customize the process | You: small skills that you can change |
| Main risk | You approve text that you did not read | You say yes to a recommendation too fast |

<div class="note">

The two ways write a spec. They differ in who asks first and in how much you must read. **We measured only the right column.**

</div>

<p class="src">Our comparison. Left column: Böckeler 2025, Zaninotto 2025, the README files of Spec Kit and of mattpocock/skills. Right column: our rehearsal of 3 December 2026.</p>

---

# Demo 2: from a need to a pull request

<div class="cols">
<div>

### The need

```text
A member wants to reserve a book
that is on loan, to get it when
it comes back.
```

One sentence. It is not a requirement yet.

### The code base

The library of demo 1, in the state of run 3: guides, sensors, gate. Plus seven skills and one workflow script.

</div>
<div>

### The steps

1. **Grilling**: `/grill-me`. Round 1 live, the teacher answers. Rounds 2 and 3 recorded.
2. **Spec**: `/to-spec` writes it as a GitHub issue.
3. **Tickets**: `/to-tickets` makes 4 issues with their blockers.
4. **Workflow**: one new agent for each ticket, then the gate. Recorded.
5. **Pull request**: the person reviews.

</div>
</div>

<p class="src">Repository: github.com/rcardin/agent-eng-workshop. The skills are copies, without changes, from github.com/mattpocock/skills (MIT).</p>

---

<!-- _class: small -->

# One question of the grilling

<div class="cols">
<div>

The agent, round 1:

> "**Q8** - **No limit on reservations per member**: A member can hold any number of reservations, on different books.
>
> ➡️ Yes, no limit for now. A limit is a business rule that `docs/domain.md` doesn't mention, so I won't invent one."

The answer of the person:

```text
Q8 no: a member has at most 3
active reservations.
```

</div>
<div>

- The agent **read the code and the glossary** before it asked.
- It found a gap and did **not** fill it. It made the gap a question.
- The recommended answer was reasonable. The person refused it. The rule of 3 was only in the head of the person.

<div class="note">

In round 3 the agent asked a question that we did not prepare: does the day of the return count in the 3 opening days of a hold?

</div>

</div>
</div>

<p class="src">Rehearsal of 3 December 2026, session log of round 1 and round 3. The question is quoted without the emoji that starts it.</p>

---

# What to watch

<div class="cols">
<div>

### In the grilling

- Which questions did you not expect?
- Which questions need the glossary of the library?
- Who makes each decision?

### In the spec and the tickets

- Is each ticket a vertical slice?
- Can a test decide each acceptance criterion?

</div>
<div>

### In the workflow

- Does each ticket start with a new context?
- Who runs the gate after each ticket?
- Where is the state of the loop?

### In the pull request

- How much must the person read?
- Is there a result that is **green and wrong**?

</div>
</div>

Make a prediction: how many questions before the first line of code?

---

<!-- _class: tight -->

# What we measured in the rehearsal

| Step | Result |
|---|---|
| Grilling | 3 rounds, **24 questions**. About 25 seconds of agent time for each round |
| Spec | Issue #1: 28 user stories, 108 lines. The agent asked to confirm the test seams first |
| Tickets | Issues #2 to #5: 4 vertical slices, 8 to 12 acceptance criteria each. #3 waits for #2, #4 and #5 wait for #3. Cost of the three steps: 0.83 USD |
| Workflow | Run 1: #2 and #3, about 4 minutes each, then the session stopped (2.84 USD). Run 2: #4 and #5, then pull request #6 (1.92 USD) |
| Final gate | Run by us: `GATE: OK`. 60 tests, 70 of 70 mutants killed, worst CRAP score 7.0 |
| Pull request | Open, not merged. 505 lines of code and 784 of tests in `src`. It also contains the setup of the demo: 2,042 lines in 40 files |

<p class="src">3 December 2026, Claude Opus 5.5, isolated configuration, one run: a single sample. The answers came from a script that the teacher approved before; in round 3 they accepted the recommendations of the agent. Issues and pull request: github.com/rcardin/agent-eng-workshop/issues/1 and /pull/6.</p>

---

<!-- _class: small -->

# What the demo shows

<div class="cols">
<div>

### The questions carry the decisions

24 questions before the first line of code. One decision of design was given to the agent: it stated its choice and waited. In round 3 a script said yes to each recommendation. That is the risk of this workflow: **a fast yes is not a decision**.

### The loop stopped, and that was useful

Run 1 stopped: in `claude -p` mode, background work is stopped 10 minutes after the last turn. A second run would do #2 and #3 again. The fix: the queue reads the commit messages and goes on from #4.

</div>
<div>

### The gate is not a report

A second agent ran the gate after each ticket. Then we ran it. No sensor changed. The glossary and the class diagram got the new terms, as the spec asked.

### The last gate is a person

The pull request waits. Legacy `LoanService` changed in two places, through a new port. Three tests name the Sunday rule. Is the feature **right**? Only the review can say.

<div class="fix">

The state of a loop is in Git and in the tracker, not in a context window.

</div>

</div>
</div>

<p class="src">Rehearsal of 3 December 2026. The logs do not show the steps inside each ticket, thus we do not count the red gates inside a ticket. A review found that the first version of the script opened a pull request also after a red gate. We fixed it after the rehearsal; the fixed version has not run again.</p>

---

<!-- _class: tight -->

# The evidence: speed

| Study | Design | Sample | Result |
|---|---|---|---|
| Peng et al., 2023 | Experiment. One new task: an HTTP server | 95 freelance developers | 55.8% faster with the assistant |
| Cui et al., 2025 | Three experiments in companies. Code completion | 4,867 developers | 26.08% more completed tasks |
| METR, 2025 | Experiment. Real issues in the developer's own repository | 16 experienced developers, 246 issues | **19% slower** with AI. They believed that they were 20% faster |
| METR, 2026 | The same design, with newer agents | 57 developers, more than 800 tasks | Raw data: 4% to 18% faster, intervals include zero. METR: "an unreliable signal" |

<div class="note">

The gain depends on the task, the code base and the year. The developers could not feel the difference.

</div>

<p class="src">Peng et al., arXiv 2302.06590 (95% interval: 21 to 89%). Cui et al., SSRN 4945566 (standard error 10.3%). METR, 10 July 2025 and 24 February 2026: it says that its bias goes against AI.</p>

---

<!-- _class: tight -->

# The evidence: delivery and quality

| Study | Design | Result |
|---|---|---|
| DORA 2024 | Survey | For each 25% more AI adoption: throughput 1.5% lower, stability 7.2% lower |
| DORA 2025 | Survey, nearly 5,000 answers | Throughput now improves. Instability still increases |
| He et al., MSR 2026 | Open source projects that adopt Cursor, with controls | Speed: "transient" increase. Warnings and complexity: "persistent" increase |
| Agarwal et al., 2026 | Open source projects that adopt agents | Warnings about 18% up, cognitive complexity about 39% up |
| Borg et al., 2025 | Experiment, 151 participants | Code written with AI was not harder to change later |
| Perry et al., CCS 2023 | User study, 47 participants, mostly students | SQL injection: 36% with AI, 7% without. The AI group was more confident |

<div class="note">

Two repository studies: more output first, then more complexity. Borg found no cost.

</div>

<p class="src">DORA 2024 and 2025 are surveys: correlation, not cause. He et al., arXiv 2511.04427. Agarwal et al., arXiv 2601.13597. Borg et al., arXiv 2507.00788. Perry et al., arXiv 2211.03622.</p>

---

<!-- _class: small -->

# The evidence: learning

<div class="cols">
<div>

Shen and Tamkin (Anthropic), 2026. An experiment.

- 52 developers, 26 in each group
- They learn a library that is new to them, with or without an AI assistant
- Then a quiz, without AI

The group with the assistant scored **4.15 points lower** on a quiz of 27 points: about **15 percentage points** lower (Cohen's d = 0.74, p = 0.01).

</div>
<div>

> "AI-enhanced productivity is not a shortcut to competence"

How they used the assistant made a difference:

- Those who **delegated** the task had the lowest scores.
- Those who asked for **explanations** and for concepts had higher scores.

<div class="note">

The authors say that this second analysis shows no causal link. The sample is small, and the quiz came immediately after the task.

</div>

</div>
</div>

<p class="src">Shen and Tamkin, "How AI Impacts Skill Formation", arXiv 2601.20245, version 3, November 2026. A chat assistant, not an agent.</p>

---

<!-- _class: small -->

# How to read this evidence

<div class="cols">
<div>

### Limits

- The tools change faster than the studies. METR says of its 2025 result: "These results are out of date."
- Small samples, or surveys with self report.
- Most studies measure **assistants**. Few measure agents, and none measures a harness.
- Speed is easy to measure. Quality and learning are not.

</div>
<div>

### What holds

- **Self report is not a measure.** METR: slower, and sure to be faster. Perry: less secure, and more confident.
- **Context decides.** The same tool helps in one place and causes damage in a different one.
- **Where studies measured a cost, it came after the speed.**

> "AI's primary role in software development is that of an amplifier. It magnifies the strengths of high-performing organizations and the dysfunctions of struggling ones."
> <small>DORA, 2025</small>

</div>
</div>

<p class="src">DORA, "State of AI-assisted Software Development", 2025, executive summary. METR, 10 July 2025.</p>

---

<!-- _class: small -->

# What stays with the person

<div class="cols">
<div>

- **Judgement.** Is this the right thing to build? Is this design good, or only permitted?
- **Domain knowledge.** In run X all the sensors were green, and a Sunday cost money. Only a person who knows the library can see that.
- **Accountability.** An agent cannot answer for a failure in production. You approve the change, thus you answer for it.
- **Learning.** You cannot review what you do not understand.

</div>
<div>

> "The bits you own are what I'd call the outer loop: decide whether it's the right way to address the problem, verify that the diagnosis and implementation are sound, approve the change, and carry the consequences of being wrong."
> <small>Addy Osmani, 2026</small>

<div class="fix">

The person is the outer gate of the onion. That is not a limit of the tools of today. It is the definition of responsibility.

</div>

</div>
</div>

<p class="src">Addy Osmani, "Software Factories, Light and Dark", 2026.</p>

---

<!-- _class: small -->

# While you are still learning

<div class="cols">
<div>

### Do

- Write the solution yourself when the goal is to **learn** the topic.
- Ask the agent to **explain**, and to ask you questions. Grilling is also a way to study.
- Read each line that you commit. If you cannot explain it, do not commit it.
- Build the harness first: tests, rules, a gate. Then give work to the agent.
- Make a prediction before you look at the result. Then compare.

</div>
<div>

### Do not

- Do not delegate a task that you could not do yourself. You cannot judge the result.
- Do not accept "it is green" as "it is correct".
- Do not measure yourself by how fast you feel.

<div class="note">

In your project, you decide how to use an agent. Say what you did, and what you checked. That is part of the engineering.

</div>

</div>
</div>

<p class="src">Our advice. It follows from Shen and Tamkin 2026, METR 2025 and the two demos.</p>

---

<!-- _class: statement -->

# An agent amplifies the engineering you already have.

---

<!-- _class: small -->

# Two lectures, one map

<div class="cols wide-left">
<div>

| Ring | It answers this failure | You build it with |
|---|---|---|
| Prompt | The model answers what you wrote | Requirements |
| Context | A prompt cannot carry the project | Documentation, glossary, UML diagrams |
| Harness | Knowledge is not a check | Tests, architecture rules, a gate |
| Loop | A person starts each session | Small tasks, a new context, a stop condition |
| Factory | One loop, one queue | Many loops, one review gate |
| Lifecycle | Fast work on the wrong thing | Requirements elicitation before, validation after |

</div>
<div>

![Onion model with seven concentric rings. From the centre: LLM, prompt, context, harness, loop, software factory, AI native lifecycle. h:370](assets/onion.svg)

<div class="fix">

Each outer ring is only as good as the rings inside it. You decide what to build, and you accept it.

</div>

</div>
</div>

---

<!-- _class: bib -->

# Sources: loops and factories

- Geoffrey Huntley, "Ralph Wiggum as a 'software engineer'", 14 July 2025. https://ghuntley.com/ralph/
- Addy Osmani, "Loop Engineering", 7 June 2026. https://addyosmani.com/blog/loop-engineering/
- Addy Osmani, "Software Factories, Light and Dark", 20 July 2026. https://addyosmani.com/blog/software-factories/
- Sandeco Macedo, "Stop Hand-Holding Your Coding Agent: Engineering the Loops that Replace Step-by-Step Prompting", arXiv 2607.00038, 28 June 2026. https://arxiv.org/abs/2607.00038
- Dan Shapiro, "The Five Levels: from Spicy Autocomplete to the Dark Factory" (levels 0 to 5), 23 January 2026. https://www.danshapiro.com/blog/2026/01/the-five-levels-from-spicy-autocomplete-to-the-software-factory/
- Justin McCarthy, "Software Factories And The Agentic Moment", StrongDM, 6 February 2026. https://factory.strongdm.ai/
- Paul Iusztin, "Inside a Software Factory", O'Reilly Radar, 4 September 2026. https://www.oreilly.com/radar/inside-a-software-factory/
- Anthropic, Claude Code documentation: workflows, subagents, worktrees, hooks. https://code.claude.com/docs
- Lecture 1 and its sources: Böckeler, "Harness engineering for coding agent users", 2026; Anthropic, "Effective context engineering for AI agents", 2025; Anthropic, "Building effective agents", 2024.

---

<!-- _class: bib -->

# Sources: lifecycle

- Raja SP, "AI-Driven Development Life Cycle: Reimagining Software Engineering", AWS DevOps Blog, 31 July 2025. https://aws.amazon.com/blogs/devops/ai-driven-development-life-cycle/
- AWS Labs, AI-DLC workflows. https://github.com/awslabs/aidlc-workflows
- GitHub, Spec Kit, README and `spec-driven.md`. https://github.com/github/spec-kit
- Den Delimarsky, "Spec-driven development with AI: Get started with a new open source toolkit", GitHub Blog, 2 September 2025. https://github.blog/ai-and-ml/generative-ai/spec-driven-development-with-ai-get-started-with-a-new-open-source-toolkit/
- Nikhil Swaminathan and Deepak Singh, "Introducing Kiro", 14 July 2025. https://kiro.dev/blog/introducing-kiro/ . Specs: https://kiro.dev/docs/specs/feature-specs/
- Birgitta Böckeler, "Understanding Spec-Driven-Development: Kiro, spec-kit, and Tessl", martinfowler.com, 15 October 2025. https://martinfowler.com/articles/exploring-gen-ai/sdd-3-tools.html
- François Zaninotto, "Spec-Driven Development: The Waterfall Strikes Back", Marmelab, 12 November 2025. https://marmelab.com/blog/2025/11/12/spec-driven-development-waterfall-strikes-back.html
- Marc Brooker, "Spec Driven Development isn't Waterfall", 2026. https://brooker.co.za/blog/2026/04/09/waterfall-vs-spec
- Matt Pocock, skills repository (MIT). https://github.com/mattpocock/skills
- Matt Pocock, "Full Walkthrough: Workflow for AI Coding", AI Engineer Europe 2026. https://ai.engineer/talks/ai-coding-workflow
- Matt Pocock, "Tracer Bullets: Keeping AI Slop Under Control", 2026. https://www.aihero.dev/tracer-bullets

---

<!-- _class: bib -->

# Sources: evidence

- Peng, Kalliamvakou, Cihon, Demirer, "The Impact of AI on Developer Productivity: Evidence from GitHub Copilot", 2023. https://arxiv.org/abs/2302.06590
- Cui, Demirer, Jaffe, Musolff, Peng, Salz, "The Effects of Generative AI on High-Skilled Work: Evidence from Three Field Experiments with Software Developers", 2025. SSRN 4945566
- Becker, Rush, Barnes, Rein, "Measuring the Impact of Early-2025 AI on Experienced Open-Source Developer Productivity", METR, 10 July 2025. https://metr.org/blog/2025-07-10-early-2025-ai-experienced-os-dev-study/
- METR, "We are Changing our Developer Productivity Experiment Design", 24 February 2026. https://metr.org/blog/2026-02-24-uplift-update/
- DORA, "Accelerate State of DevOps 2024". https://services.google.com/fh/files/misc/2024_final_dora_report.pdf
- DORA, "State of AI-assisted Software Development", 2025. https://services.google.com/fh/files/misc/2025_state_of_ai_assisted_software_development.pdf
- He, Miller, Agarwal, Kästner, Vasilescu, "Speed at the Cost of Quality: How Cursor AI Increases Short-Term Velocity and Long-Term Complexity in Open-Source Projects", MSR 2026. https://arxiv.org/abs/2511.04427
- Agarwal, He, Vasilescu, "AI IDEs or Autonomous Agents? Measuring the Impact of Coding Agents on Software Development", 2026. https://arxiv.org/abs/2601.13597
- Borg et al., "Echoes of AI: Investigating the Downstream Effects of AI Assistants on Software Maintainability", 2025. https://arxiv.org/abs/2507.00788
- Perry, Srivastava, Kumar, Boneh, "Do Users Write More Insecure Code with AI Assistants?", ACM CCS 2023. https://arxiv.org/abs/2211.03622
- Shen, Tamkin, "How AI Impacts Skill Formation", Anthropic, 2026. https://arxiv.org/abs/2601.20245

---

# The material is in the repository

<div class="cols wide-left">
<div>

- The slides of the two lectures, as PDF and as Markdown
- The demo project with its sensors: `demo/`
- The scripts that start the demos: `scripts/`
- The results of the rehearsal, as branches and as a pull request

### github.com/rcardin/agent-eng-workshop

Code: MIT License. Slides: CC BY 4.0.

</div>
<div>

![QR code that points to the GitHub repository of the course h:400](assets/repo-qr.svg)

</div>
</div>
