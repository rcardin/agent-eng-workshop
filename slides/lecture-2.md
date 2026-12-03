---
marp: true
theme: frappe
paginate: true
size: 16:9
title: "Agentic Software Engineering, Lecture 2"
description: "The System: Loops, Factories, Lifecycle"
lang: en
style: |
  .hljs-subst { color: var(--peach); }
---

<!-- _class: lead -->
<!-- _paginate: false -->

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

> "The agent forgets, the repo doesnt."
> <small>Addy Osmani, "Loop Engineering", 2026</small>

<div class="fix">

A loop does not make the agent better. It repeats the harness that you have. A loop around a weak harness makes errors faster.

</div>

<p class="src">The five parts are our grouping, from Huntley 2025, Osmani 2026 and Macedo 2026 (arXiv 2607.00038).</p>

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

<!-- _class: small -->

# The loop runs while you do not watch

<div class="cols">
<div>

### What changes

- No person reads each step. The **sensors** are the only check in the loop.
- The agent that writes must not be the agent that judges. Use a second session, with a new context, as the reviewer.
- A wrong ticket makes wrong code, many times.

### What it costs

- Each turn uses tokens. Set a maximum number of turns.
- The loop writes faster than you read. Your review time is the limit.

</div>
<div>

> "its still early, I'm skeptical and you absolutely have to be careful about token costs"
> <small>Addy Osmani, "Loop Engineering", 2026</small>

<div class="fail">

Run X of demo 1 was **green and wrong**. In a loop, no person sees that result before the next task starts on it.

</div>
<div class="fix">

Give the loop tasks that a check can decide. Keep the others for a session with a person.

</div>

</div>
</div>

<p class="src">Maker and checker: Osmani 2026. The limit of review: Osmani, "Software Factories, Light and Dark", 2026.</p>

---

<!-- _class: small -->

# From a loop to a graph <span class="tag">Claude Code</span>

<div class="cols wide-left">
<div>

```js
export const meta = {
  name: 'implement-tickets',
  description: 'Implement each ticket, then review it',
  phases: [{ title: 'Implement' }, { title: 'Review' }],
}

for (const ticket of args.tickets) {
  await agent(`Implement issue #${ticket}, test first.
               Run ./gate.sh before you stop.`,
              { label: `impl:${ticket}`, phase: 'Implement' })

  const reviews = await parallel([
    () => agent(`Review the diff against CLAUDE.md`,
                { label: 'standards', phase: 'Review' }),
    () => agent(`Review the diff against issue #${ticket}`,
                { label: 'spec', phase: 'Review' }),
  ])
  // one more agent fixes the findings
}
```

<p class="cap"><code>.claude/workflows/implement-tickets.js</code>, a sketch for demo 2.</p>

</div>
<div>

- A **workflow** is a script. Plain JavaScript.
- `agent()` starts one agent with its own context.
- `parallel()` runs agents at the same time.
- `pipeline()` sends each item through stages.
- `phase()` and `meta` give names to the steps.

<div class="note">

The control flow is **code**. The model does not decide the order of the steps. It decides only inside each step.

</div>

</div>
</div>

<!-- TODO demo 2: replace this sketch with the script that the rehearsal used. -->

---

# The graph, in UML

<div class="cols">
<div>

Patterns that you know:

- **Pipes and Filters.** Each agent reads the output of the step before it.
- **Mediator.** The script is the only part that knows all the agents. The agents do not talk to each other.

<div class="note">

One difference. A filter is deterministic. An agent is not. Thus each step needs its own check.

</div>

Many graphs at the same time: a factory.

</div>
<div>

![UML activity diagram of the workflow. While there is a next ticket: one agent implements the ticket test first, then two agents review in parallel, one against the standards and one against the spec. If there are findings, one more agent fixes them. At the end, open the pull request. h:520](assets/workflow.svg)

</div>
</div>

---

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

> A dark software factory: "code ships that no human has read, verified only by other machines."

> "But if people stop reading, they'll stop understanding your software."

<p class="src">Addy Osmani, "Software Factories, Light and Dark", 20 July 2026. The table is our summary. Osmani names the risk of the dark factory "comprehension debt".</p>

---

<!-- _class: tight -->

# Five levels of automation

Dan Shapiro uses the levels of driving automation as a model.

| Level | Shapiro's image | Your role |
|---|---|---|
| 0 | Your parents' Volvo | You write each character |
| 1 | Lane keeping and cruise control | You give small, separate tasks to the AI |
| 2 | Autopilot on the highway | You pair with the AI. "You are not done" |
| 3 | A Waymo with a safety driver | A manager. "Your life is diffs" |
| 4 | A robotaxi | You write specs, you review plans, you check the tests |
| 5 | The dark factory | "a black box that turns specs into software" |

<div class="note">

Shapiro: "almost everyone tops out" at level 3. At level 5 he knows "a handful of people", in teams of fewer than five persons.

</div>

<p class="src">Dan Shapiro, "The Five Levels: from Spicy Autocomplete to the Dark Factory", 23 January 2026. Column 3 is our summary, with his words in quotation marks.</p>

---

<!-- _class: small -->

# A dark factory that exists: StrongDM

<div class="cols">
<div>

> "Code must not be written by humans"
> "Code must not be reviewed by humans"
> <small>Justin McCarthy, StrongDM, 6 February 2026</small>

How they replace the review:

- **Scenarios** in place of tests: end to end user stories, kept outside the code base, so that the agent cannot rewrite them.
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

</div>
<div>

![Onion model with the AI native lifecycle ring highlighted h:450](assets/onion-lifecycle.svg)

</div>
</div>

---

<!-- _class: small -->

# One proposal: AI-DLC

<div class="cols">
<div>

AWS, 2025: the **AI-Driven Development Life Cycle**.

> "an AI-Centric transformative approach to software development"
> <small>Raja SP, AWS, 2025</small>

| Phase | What occurs |
|---|---|
| **Inception** | The AI turns an intent into requirements and units of work. The team validates them together |
| **Construction** | The AI proposes design, code and tests. The team decides |
| **Operations** | The AI manages infrastructure as code and deployments. The team oversees |

</div>
<div>

### What is new, what is not

- The **AI proposes**, the **team decides**. The direction of the conversation changes.
- A "bolt" replaces the sprint. It has a length of hours or days.
- Requirements, design, construction, operation: you know these phases.

<div class="note">

Is a software factory the same thing as AI-DLC? No. The factory is the **machine**. The lifecycle is the **process** that says what the machine builds and who accepts it.

</div>

</div>
</div>

<p class="src">Raja SP, "AI-Driven Development Life Cycle: Reimagining Software Engineering", AWS, 23 July 2025. The descriptions of the phases are our summary.</p>

---

<!-- _class: small -->

# Spec driven development

A **specification** is the first artifact. The code comes from it.

<div class="cols">
<div>

### GitHub Spec Kit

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

<p class="src">github.com/github/spec-kit, README and spec-driven.md. kiro.dev/docs/specs. The agent writes these files from a short prompt. The person reviews them.</p>

---

<!-- _class: tight -->

# Three levels of "spec driven"

Birgitta Böckeler compared the tools and found three different ideas with one name.

| Level | Her definition | After the task |
|---|---|---|
| **Spec first** | "A well thought-out spec is written first, and then used in the AI-assisted development workflow for the task at hand." | The spec can go |
| **Spec anchored** | "The spec is kept even after the task is complete, to continue using it for evolution and maintenance" | The spec stays, with the code |
| **Spec as source** | "only the spec is edited by the human, the human never touches the code." | The code is generated output |

<div class="note">

You know the third idea: Model Driven Development. Böckeler says that spec as source "might end up with the downsides of both MDD and LLMs".

</div>

<p class="src">Birgitta Böckeler, "Understanding Spec-Driven-Development: Kiro, spec-kit, and Tessl", martinfowler.com, 15 October 2025.</p>

---

<!-- _class: small -->

# Is it waterfall again?

<div class="cols">
<div>

### The critique

François Zaninotto: spec driven development is "a step in the wrong direction".

- One example with Spec Kit gave 8 files and about 1,300 lines of text.
- "Developers spend most of their time reading long Markdown files"

Böckeler, on a small bug: "like using a sledgehammer to crack a nut". And: "I'd rather review code than all these markdown files."

</div>
<div>

### The defence

Marc Brooker (AWS): it is not waterfall, because

> "the specification is the thing being iterated on, rather than the implementation."

<div class="note">

The two sides agree on one point. The cost is the **text that a person must read**. They do not agree on which text is better to read: the spec or the code.

</div>

</div>
</div>

<p class="src">Zaninotto, "Spec-Driven Development: The Waterfall Strikes Back", Marmelab, 2025. Brooker, "Spec Driven Development isn't Waterfall", 2026. Böckeler 2025.</p>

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
- The spec is short, because it only records decisions that you made.

### The slice

`to-tickets` asks for slices that go through all the layers, and each one must fit "in a single fresh context window".

<div class="note">

This is requirements elicitation. The agent is the analyst. You are the stakeholder.

</div>

</div>
</div>

<p class="src">github.com/mattpocock/skills, files grilling/SKILL.md and to-tickets/SKILL.md, read on 2 December 2026.</p>

---

<!-- _class: tight -->

# Two ways, compared

| | Spec driven tools | Grilling workflow |
|---|---|---|
| Who asks the questions | You write a short prompt. The agent expands it | The agent asks. You answer |
| What you review | Long documents: requirements, design, tasks | Your own decisions, then the code |
| Life of the spec | Kept and updated (the aim) | Closed with the issue. Code, tests and glossary stay |
| Who owns the process | The tool | You: small skills that you can change |
| Main risk | You approve text that you did not read | The decisions stay only in your head |

<div class="note">

The two ways write a spec. They differ in who asks, what stays, and how much you must read.

</div>

<p class="src">Our comparison, from the sources of the four slides before this one. Pocock states his position against "specs to code" in his talk at AI Engineer Europe 2026.</p>

---

# You know this work

| Course topic | Where it is in the lifecycle |
|---|---|
| Requirements elicitation | The grilling session. The questions find the gaps |
| Use cases and scenarios | The acceptance criteria of a spec. The scenarios of StrongDM |
| UML | A shared model that the person and the agent can read |
| Iterative development | Thin vertical slices, one ticket for each context |
| Verification | The gate in each loop |
| Validation | The person at the outer gate |

<div class="fix">

The agents take the construction. The work that stays with you is the work of the first and of the last phase: to decide what to build, and to accept it.

</div>

---

<!-- TODO demo 2 -->

# Demo 2: from a need to a pull request

<div class="cols">
<div>

### The need

```text
A member wants to reserve a book
that is on loan.
```

One sentence. It is not a requirement yet.

### The code base

The library of demo 1, in the state of run 3: guides, sensors, gate.

</div>
<div>

### The steps

1. **Grilling**, live. The teacher answers. About 6 minutes.
2. **Spec**: `to-spec` writes it as a GitHub issue.
3. **Tickets**: `to-tickets` makes 3 or 4 issues.
4. **Workflow**: one agent for each ticket, then review. Recorded, shown at a higher speed.
5. **Pull request**: the person reviews.

</div>
</div>

<p class="src">Repository: github.com/rcardin/agent-eng-workshop. TODO demo 2: confirm the steps after the rehearsal.</p>

---

<!-- TODO demo 2 -->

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
- When is the gate red? Who reads the failure?
- What does the reviewer agent find?

### In the pull request

- How much must the person read?
- Is there a result that is **green and wrong**?

</div>
</div>

Make a prediction: how many questions before the first line of code?

---

<!-- TODO demo 2 -->
<!-- _class: tight -->

# What we measured in the rehearsal

| Step | What we count | Result |
|---|---|---|
| Grilling | Questions, decisions, minutes | TODO |
| Spec | Lines of the issue | TODO |
| Tickets | Number, and which block which | TODO |
| Workflow | Agents, gate failures, minutes, USD | TODO |
| Review agents | Findings, and how many were real | TODO |
| Pull request | Changed lines that the person reads | TODO |
| Domain | A rule that no sensor checks | TODO |

<div class="note">

TODO demo 2: fill this table from the rehearsal. Do not show it before.

</div>

<p class="src">TODO demo 2: date, model and configuration of the rehearsal.</p>

---

<!-- TODO demo 2 -->

# What the demo shows

<div class="cols">
<div>

Each ring was in the demo:

- **Prompt**: one sentence of need
- **Context and harness**: the repository of run 3
- **Loop**: one ticket, one new context
- **Graph**: the workflow script
- **Lifecycle**: grilling before, review after

</div>
<div>

Where the person was:

- At the start: the **decisions** of the grilling
- In the middle: the approval of the tickets
- At the end: the **review** of the pull request

<div class="note">

TODO demo 2: add the lessons that the rehearsal gives. Do not write them before.

</div>

</div>
</div>

---

<!-- _class: tight -->

# The evidence: speed

| Study | Design | Sample | Result |
|---|---|---|---|
| Peng et al., 2023 | Experiment. One new task: an HTTP server | 95 freelance developers | 55.8% faster with the assistant |
| Cui et al., 2025 | Three experiments in companies. Code completion | 4,867 developers | 26.08% more completed tasks |
| METR, 2025 | Experiment. Real issues in the developer's own repository | 16 experienced developers, 246 issues | **19% slower** with AI. They believed that they were 20% faster |
| METR, 2026 | The same design, with newer agents | 57 developers, more than 800 tasks | No clear effect. METR: "an unreliable signal" |

<div class="note">

A small new task: a large gain. A mature code base and an expert: no gain, or a loss. And the developers could not feel the difference.

</div>

<p class="src">Peng et al., arXiv 2302.06590 (95% interval: 21 to 89%). Cui et al., SSRN 4945566 (standard error 10.3%). METR, 10 July 2025 and 24 February 2026.</p>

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
| Perry et al., CCS 2023 | User study, 47 participants | SQL injection: 36% with AI, 7% without. The AI group was more confident |

<div class="note">

The pattern that repeats: more output first, then a cost in stability or complexity.

</div>

<p class="src">DORA 2024 and 2025 are surveys: correlation, not cause. He et al., arXiv 2511.04427. Agarwal et al., arXiv 2601.13597. Borg et al., arXiv 2507.00788. Perry et al., arXiv 2211.03622.</p>

---

<!-- _class: small -->

# The evidence: learning

<div class="cols">
<div>

Shen and Tamkin (Anthropic), 2026. An experiment.

- 52 software engineers, most of them junior
- They learn a library that is new to them, with or without an AI assistant
- Then a quiz, without AI

| | Quiz score |
|---|---|
| With the assistant | **50%** |
| Without | **67%** |

The AI group was about two minutes faster. The difference was not significant.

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

<p class="src">Shen and Tamkin, "How AI Impacts Skill Formation", arXiv 2601.20245, 2026. A chat assistant, not an agent.</p>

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
- **Speed arrives first. The cost arrives later.**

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
| Context | A prompt cannot carry the project | Documentation, glossary, diagrams |
| Harness | Knowledge is not a check | Tests, architecture rules, a gate |
| Loop | A person starts each session | Small tasks, a new context, a stop condition |
| Factory | One loop, one queue | Many loops, one review gate |
| Lifecycle | Fast work on the wrong thing | Elicitation before, validation after |

</div>
<div>

![Onion model with seven concentric rings. From the centre: LLM, prompt, context, harness, loop, software factory, AI native lifecycle. h:400](assets/onion.svg)

<div class="fix">

Each outer ring is only as good as the rings inside it.

</div>

</div>
</div>

---

<!-- _class: bib -->

# Sources: loops and factories

- Geoffrey Huntley, "Ralph Wiggum as a 'software engineer'", 14 July 2025. https://ghuntley.com/ralph/
- Addy Osmani, "Loop Engineering", 7 June 2026. https://addyosmani.com/blog/loop-engineering/
- Addy Osmani, "Software Factories, Light and Dark", 20 July 2026. https://addyosmani.com/blog/software-factories/
- Sandeco Macedo, loop specification, arXiv 2607.00038, 28 June 2026. https://arxiv.org/abs/2607.00038
- Dan Shapiro, "The Five Levels: from Spicy Autocomplete to the Dark Factory", 23 January 2026. https://www.danshapiro.com/blog/2026/01/the-five-levels-from-spicy-autocomplete-to-the-software-factory/
- Justin McCarthy, "Software Factories And The Agentic Moment", StrongDM, 6 February 2026. https://factory.strongdm.ai/
- Paul Iusztin, "Inside a Software Factory", O'Reilly Radar, 4 September 2026. https://www.oreilly.com/radar/inside-a-software-factory/
- Anthropic, Claude Code documentation: workflows, subagents, worktrees, hooks. https://code.claude.com/docs
- Lecture 1 and its sources: Böckeler, "Harness engineering for coding agent users", 2026; Anthropic, "Effective context engineering for AI agents", 2025; Anthropic, "Building effective agents", 2024.

---

<!-- _class: bib -->

# Sources: lifecycle

- Raja SP, "AI-Driven Development Life Cycle: Reimagining Software Engineering", AWS DevOps Blog, 23 July 2025. https://aws.amazon.com/blogs/devops/ai-driven-development-life-cycle/
- AWS Labs, AI-DLC workflows. https://github.com/awslabs/aidlc-workflows
- GitHub, Spec Kit, README and `spec-driven.md`. https://github.com/github/spec-kit
- Den Delimarsky, "Spec-driven development with AI: Get started with a new open source toolkit", GitHub Blog, 2 September 2025. https://github.blog/ai-and-ml/generative-ai/spec-driven-development-with-ai-get-started-with-a-new-open-source-toolkit/
- Nikhil Swaminathan and Deepak Singh, "Introducing Kiro", 14 July 2025. https://kiro.dev/blog/introducing-kiro/ . Specs: https://kiro.dev/docs/specs/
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
