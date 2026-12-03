---
marp: true
theme: frappe
paginate: true
size: 16:9
title: "Agentic Software Engineering, Lecture 1"
description: "The Agent: Prompt, Context, Harness"
lang: en
---

<!-- _class: lead -->
<!-- _paginate: false -->

# Agentic Software Engineering

## Lecture 1 · The Agent: Prompt, Context, Harness

Software Engineering

---

# Two lectures, one map

<div class="cols">
<div>

### What you get

- A **map** of the field and its vocabulary.
- A way to **judge** where an agent helps and where it causes damage.

### What you do not get

- An explanation of how LLMs work.
- A course on one tool.

</div>
<div>

### Lecture 1: the agent

How one developer works with one agent.
Prompt, context, harness.

### Lecture 2: the system

How an organization works with many agents.
Loops, factories, lifecycle.

<div class="note">

The examples use Claude Code. The concepts do not depend on it.

</div>

</div>
</div>

---

# Chat, assistant, agent

| | Chat | Assistant | Coding agent |
|---|---|---|---|
| Where it works | A browser tab | Your editor | Your repository and your shell |
| Unit of work | An answer | A line, a function | A task |
| Who runs the code | You | You | The agent |
| Who reads the errors | You | You | The agent, then you |

A **tool** is an action that the model can ask for: read a file, edit a file, run a command.

> Agents "are typically just LLMs using tools based on environmental feedback in a loop."
> <small>Anthropic, "Building effective agents", 2024</small>

---

# The inner loop, in UML

<div class="cols">
<div>

- The **model** only chooses the next step.
- The **harness** is the program around the model. It builds the context and starts the tools.
- The **environment** answers with facts: a compiler error, a test result.

<div class="note">

The loop ends when the model asks for no more tools. That does not mean that the work is correct.

</div>

</div>
<div>

![UML activity diagram with four swimlanes: person, harness, model, environment. The person states the goal. The harness builds the context. The model chooses the next step. If the step is a tool call, the tool runs in the environment and the loop repeats. If not, the person reads the answer. h:500](assets/agent-loop.svg)

</div>
</div>

---

# The onion

<div class="cols wide-right">
<div>

Each ring is an answer to a **failure mode** of the ring inside it.

**Today**
LLM, prompt, context, harness.

**Next lecture**
An **outer loop** around many inner loops, the software factory, the AI native lifecycle.

<div class="note">

The names "context engineering" and "harness engineering" come from posts of 2025 and 2026.

</div>

</div>
<div>

![Onion model with seven concentric rings. From the centre: LLM, prompt, context, harness, loop, software factory, AI native lifecycle. h:540](assets/onion.svg)

</div>
</div>

---

<!-- _class: small -->

# The model is a black box

<div class="cols wide-left">
<div>

What an engineer must know about it:

- **Text in, text out.** It proposes. It does not execute.
- **It completes what you wrote.** It fills each gap with a probable answer.
- **Not deterministic.** Same input, different outputs.
- **A finite context window.** The window is all the text that the model reads at one step. Its size is counted in **tokens**, which are pieces of words.
- **No memory** between sessions.
- **No knowledge of your repository.**

<div class="fix">

We do not change the model. We engineer everything around it.

</div>

</div>
<div>

![Onion model with the LLM core highlighted h:450](assets/onion-llm.svg)

</div>
</div>

---

# Prompt engineering

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** A model alone answers the question that you wrote, not the question that you meant.

</div>
<div class="fix">

**Answer.** Write the instruction with care: goal, constraints, examples, definition of done.

</div>

> "methods for writing and organizing LLM instructions for optimal outcomes"
> <small>Anthropic, "Effective context engineering for AI agents", 2025</small>

</div>
<div>

![Onion model with the prompt ring highlighted h:450](assets/onion-prompt.svg)

</div>
</div>

---

# A prompt is a requirement

<div class="cols">
<div>

```text
Add loan renewal.
```

What this prompt does not say:

- How many days? From which date?
- Is there a limit?
- What about an overdue loan?
- How do we know that it works?
- In which layer does the rule go?

</div>
<div>

```text
Add loan renewal.
- A renewal moves the due date to
  14 days after the current due date.
- A loan can be renewed 2 times
  at most.
- An overdue loan cannot be renewed.
- Add the CLI command: renew <book>
- Done when a test for each rule
  passes.
```

</div>
</div>

<div class="note">

The second prompt still does not say the layer. That is not a fact about this task. It is a fact about the project.

</div>

---

# You know these faults

A prompt has the quality attributes of a requirement.

| Attribute | In a requirement | In a prompt |
|---|---|---|
| Not ambiguous | One interpretation only | "14 days after the current due date" |
| Complete | All the cases are covered | Limit, overdue loan, error message |
| Verifiable | A test can decide | "Done when a test for each rule passes" |
| Consistent | No conflict with other requirements | No conflict with the project rules |

<div class="fix">

Agents do not make requirements analysis obsolete. It is the first skill that they need from you.

</div>

The prompt is the only ring that you write again for each task. The other rings stay in the repository.

<p class="src">The four attributes are our selection from the usual lists of requirement qualities.</p>

---

# Context engineering

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** A good prompt cannot carry the project: architecture, conventions, history.

</div>
<div class="fix">

**Answer.** Change the question. It was "what do I say?". It becomes "what does the agent see, at each step of the loop?".

</div>

> "the set of strategies for curating and maintaining the optimal set of tokens (information) during LLM inference..."

</div>
<div>

![Onion model with the context ring highlighted h:450](assets/onion-context.svg)

</div>
</div>

<p class="src">Anthropic, "Effective context engineering for AI agents", 2025</p>

---

<!-- _class: small -->

# The context window is a budget

<div class="cols wide-right">
<div>

### In the window at step *n*

- The instructions of the tool vendor
- The project instructions
- Your prompt
- Each file that the agent read
- The output of each command
- The conversation up to now

Your prompt is a small part of the total.

</div>
<div>

| Move | For an agent | It is near to |
|---|---|---|
| **Select** | Give the task its files, not the repository | Interface Segregation: depend only on what you use |
| **Load on demand** | An index first, the details when they are used | Virtual Proxy, lazy loading |
| **Compress** | A summary replaces the old steps. The detail is lost | A snapshot in place of a log |
| **Isolate** | A subtask gets its own window and returns only its result | A function with local scope, a separate process |

</div>
</div>

> Context "must be treated as a finite resource with diminishing marginal returns."
> <small>Anthropic, 2025. The same article names the effect "context rot": more tokens, less accurate recall.</small>

<p class="src">Anthropic, "Effective context engineering for AI agents", 2025. The four moves are our grouping.</p>

---

# Documentation is context

<div class="cols wide-left">
<div>

![Simplified UML class diagram of the demo project, a hexagonal architecture. The two adapters are at the top, the application is in the middle, the domain is at the bottom. All the dependencies point down, toward the domain. h:480](assets/architecture-slide.svg)

</div>
<div>

The agent reads the documents that you write for people.

- The architecture
- **UML as text**: this diagram is a PlantUML file in the repository
- The glossary
- The design decisions

<div class="note">

A false diagram misleads the agent, as it misleads a new colleague.

</div>

</div>
</div>

<p class="src">Simplified from demo/docs/architecture.puml</p>

---

<!-- _class: tight -->

# Context <span class="tag">Claude Code</span>

| Move | Realization |
|---|---|
| Select | `CLAUDE.md`: project instructions that load at session start. A file in `.claude/rules/` with `paths` loads only when the agent touches matching files |
| Load on demand | A **skill** is a procedure in a file. Only its name and description are in context at startup. Its body enters when it is called |
| Compress | **Compaction**: a summary replaces the start of a long conversation |
| Isolate | A **subagent** is a second agent with its own context window. Only its summary returns to the parent |
| Inspect | `/context` |

<div class="note">

These mechanisms are part of the harness. Context engineering is the principle that they serve.

</div>

<p class="src">Claude Code documentation: memory, skills, subagents</p>

---

# Harness engineering

<div class="cols wide-left">
<div>

<div class="fail">

**Failure mode.** The agent read the rules. It breaks one, and then it says "done". Context is advice. Nothing checks the result.

</div>
<div class="fix">

**Answer.** Build the environment around the agent: **guides** that steer it before it acts, **sensors** that check the result after.

</div>

> "I've grown to calling this 'harness engineering.'"
> <small>Mitchell Hashimoto, "My AI Adoption Journey", February 2026</small>

</div>
<div>

![Onion model with the harness ring highlighted h:450](assets/onion-harness.svg)

</div>
</div>

---

# Two harnesses

> "The term harness has emerged as a shorthand to mean everything in an AI agent except the model itself [...] That is a very wide definition, and therefore worth narrowing down"
> <small>Birgitta Böckeler, martinfowler.com, April 2026</small>

| | Builder harness | User harness |
|---|---|---|
| Who makes it | The vendor of the agent | You, in your repository |
| Example | Claude Code: the inner loop, the tools | `CLAUDE.md`, the skills, the gate, the hooks |
| For us | A product, like the model | The object of harness engineering |

<div class="fix">

The guides are the context ring, seen from the harness side. The harness ring adds two things: **sensors** and **constraints**.

</div>

<p class="src">Böckeler, "Harness engineering for coding agent users", 2026</p>

---

<!-- _class: small -->

# Guides and sensors

<div class="cols">
<div>

**Guides** are *feedforward*: they act before the action. The agent can ignore a guide.

**Sensors** are *feedback*: they act after the action, on its result. When a sensor blocks, the agent cannot ignore it.

<div class="note">

A guide alone is not checked. A sensor alone gives trial and error.

</div>

Today the sensors are programs: *computational* sensors. Böckeler also describes *inferential* sensors, for example a review by a second model. See lecture 2.

</div>
<div>

![UML activity diagram with three swimlanes: person, agent, sensors. The person writes the guides. The agent changes the code. The sensors check the result. If the check fails, the agent reads the failure and changes the code again. If it passes, the person reviews the rest. h:500](assets/guides-sensors.svg)

</div>
</div>

<p class="src">Guides and sensors: Böckeler, "Harness engineering for coding agent users", 2026</p>

---

# Guide: the project instructions

<div class="cols wide-left">
<div>

```text
## Architecture
The diagram is in @docs/architecture.puml.
Dependencies point inward:
adapter → application → domain.

- `domain`: the business rules.
  No dependency outside `java.*`.
- `application.port.in`: one use case
  interface for each operation.
- `application.service`: orchestration only.
  A rule belongs in the domain.

## Definition of done
`./gate.sh` exits 0.
- Fix the cause. Do not change a threshold,
  a rule, or the gate.
```

</div>
<div>

`demo/CLAUDE.md`, shortened.

- It uses the **pattern names** of the course: port, adapter, use case.
- It imports the **UML** source.
- It gives the **definition of done** as one command.
- It says what is **not permitted**.

Keep it short. The documentation gives a target of less than 200 lines.

</div>
</div>

---

# Guide: a skill is a procedure

<div class="cols">
<div>

```text
---
name: summarize-changes
description: Summarizes uncommitted
  changes and flags anything risky.
  Use when the user asks what changed.
---
!`git diff HEAD`
Summarize the changes above in two or
three bullet points, then list any
risks.
```

<p class="cap"><code>.claude/skills/&lt;name&gt;/SKILL.md</code></p>

</div>
<div>

A skill is a procedure that the agent loads when the task needs it.

- Only the **description** uses context all the time.
- The **body** enters when the skill is called.

Think of the way of working of your team, as files: how to review code, how to write a use case, how to do TDD.

<div class="note">

Lecture 2 uses a set of skills as a complete workflow.

</div>

</div>
</div>

<p class="src">Adapted from an example in the Claude Code documentation: skills</p>

---

<!-- _class: tight -->

# Sensors: six checks, one command

| Sensor | Tool | It protects | You studied it as |
|---|---|---|---|
| Format | Spotless | One style, small diffs | Coding conventions |
| Tests | JUnit 5 | The behaviour | Unit testing |
| Architecture rules | ArchUnit | The direction of dependencies | Hexagonal architecture |
| Lint | PMD | Against known bad constructs | Static analysis |
| CRAP | JaCoCo and a script | Simple methods that have tests | Complexity and coverage |
| Mutation testing | PIT | The strength of the tests | Test adequacy |

<div class="cols">
<div>

```text
$ ./gate.sh
CRAP: OK. 22 methods, worst score 6.0,
  threshold 8.0
>> Generated 10 mutations Killed 10 (100%)
GATE: OK
```

</div>
<div>

Exit code 0 means: you may commit.

Each of these sensors is deterministic. The same code gives the same verdict, for a person and for an agent.

</div>
</div>

---

# Sensor: the architecture as a test

```java
@ArchTest
static final ArchRule DOMAIN_IS_PURE =
    classes()
        .that().resideInAPackage("..domain..")
        .should().onlyDependOnClassesThat()
        .resideInAnyPackage("..domain..", "java..")
        .because(
            "the domain holds the business rules and must not know"
                + " use cases, ports or adapters."
                + " Fix: move the rule into a domain class,"
                + " or pass the data in as a parameter");
```

- The rule of your architecture document, as code that can fail.
- The `because` text has a reader: the agent. It gives the reason and the fix.

<p class="src">demo/src/test/java/dev/workshop/library/ArchitectureTest.java. The line breaks are changed for the slide.</p>

---

<!-- _class: out small -->

# The output of a sensor is an interface

```text
GATE: FAILED
Tests run: 4, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.384 s <<< FAILURE! -- in
    dev.workshop.library.ArchitectureTest
dev.workshop.library.ArchitectureTest.DOMAIN_IS_PURE -- Time elapsed: 0.380 s <<< FAILURE!
ArchitectureTest.DOMAIN_IS_PURE Architecture Violation [Priority: MEDIUM] - Rule 'classes that reside
    in a package '..domain..' should only depend on classes that reside in any package ['..domain..',
    'java..'], because the domain holds the business rules and must not know use cases, ports or
    adapters. Fix: move the rule into a domain class, or pass the data in as a parameter' was violated
    (2 times):
Tests run: 20, Failures: 1, Errors: 0, Skipped: 0
Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.6.1:test (default-test) on
    project library-loans: There are test failures.
Full log: demo/target/gate.log
```

<div class="cols">
<div>

- **Quiet on success.** Three lines, not three hundred.
- **Specific on failure.** What, where, and the fix. Here the *where* is missing: a defect in our filter.

</div>
<div>

- **Say what is not permitted.** "Do not change the threshold."
- **Keep the full log in a file**, not in the context.

</div>
</div>

<p class="src">Output of demo/gate.sh when the domain calls a port. Long lines are wrapped for the slide.</p>

---

<!-- _class: out small -->

# Sensor: CRAP

Change Risk Analysis and Predictions: a metric by Savoia and Evans, for a method *m*.

```text
CRAP(m) = comp(m)² × (1 - cov(m))³ + comp(m)
```

<div class="cols">
<div>

- `comp`: cyclomatic complexity
- `cov`: test coverage, from 0 to 1. Our script uses the lower of instruction and branch coverage from JaCoCo. The authors use basis path coverage.

</div>
<div>

- The authors chose **30** as an initial threshold.
- Our threshold is **8**, a value for the demo. With full coverage, CRAP is equal to the complexity: 8 independent paths at most.

</div>
</div>

```text
CRAP: FAILED. Threshold is 8.0.
  dev.workshop.library.domain.Loan.status: CRAP 20.0 (complexity 4, coverage 0%)
Fix: make the method simpler (extract methods with intention-revealing names) or cover its
    branches with tests. Do not change the threshold.
```

<div class="note">

CRAP limits complexity, not length. An agent writes a method with many branches at no cost. You are the one who must read it.

</div>

<p class="src">Savoia, "Pardon My French, But This Code Is C.R.A.P. (2)" and "The Code C.R.A.P. Metric Hits the Fan", Artima, 2007. Output of demo/gate.sh, long lines wrapped.</p>

---

<!-- _class: out small -->

# Sensor: mutation testing

<div class="cols wide-left">
<div>

```java
public boolean canRenew(LocalDate today) {
  return !returned && !today.isAfter(dueDate);
}

@Test
void anOpenLoanCanBeRenewed() {
  assertThat(loan.canRenew(TODAY)).isTrue();
}
```

</div>
<div>

The agent writes the code **and** the tests. Green tests are then weak evidence.

Here the test passes and line coverage is 100%. PIT changes the code and runs the tests again. A change that no test detects is a **mutant that survived**.

</div>
</div>

```text
Mutation score of 92 is below threshold of 100
  SURVIVED at dev.workshop.library.domain.Loan.canRenew (line 19): replaced boolean return with
    true for dev/workshop/library/domain/Loan::canRenew
Fix: each line above is a change to the code that no test detects. Add a test that fails for
    that change. Do not change the threshold.
```

<div class="fix">

Coverage tells you which code the tests run. Mutation testing tells you which code the tests check. Our threshold of 100% is a value for the demo: equivalent mutants make it unrealistic on a real project.

</div>

<p class="src">Output of demo/gate.sh for this code. Long lines are wrapped for the slide.</p>

---

<!-- _class: tight -->

# Backpressure: two levels of hooks

Backpressure is a word that we borrow, loosely, from reactive streams. Here the checks push back on the agent, until the work passes.

| | Agent hook | Git hook |
|---|---|---|
| Run by | The harness of the agent | Git |
| When | Before a tool, after a tool, when the agent stops | Before a commit enters the history |
| It stops | This agent | Each committer, person or agent |
| In our project | `Stop` runs the gate and sends the agent back **one time** | `pre-commit` runs the gate: the **hard block** |

- Install the Git hook one time for each clone: `git config core.hooksPath .githooks`
- `git commit --no-verify` skips a Git hook. A `deny` rule for the agent closes this most common exit, not all the exits.

---

<!-- _class: tight -->

# Harness <span class="tag">Claude Code</span>

| Part | Kind | Realization |
|---|---|---|
| Instructions | Guide | `CLAUDE.md`, with `@path` imports |
| Procedures | Guide | `.claude/skills/<name>/SKILL.md` |
| Agent events | Sensor | Hooks in `.claude/settings.json`. With exit code 2, `PreToolUse` and `Stop` block, and the text on stderr goes to the model. `PostToolUse` only reports: the tool already ran |
| Limits | Constraint | `permissions`: `allow`, `ask`, `deny`. A `deny` rule wins. The sandbox limits the file system and the network |
| No person | Structure | `claude -p "task"` runs the task without interaction and exits. See lecture 2 |

<div class="note">

The sensors themselves are not Claude Code. They are Maven, JUnit, ArchUnit, PMD, JaCoCo and PIT. A different agent can use the same gate.

</div>

<p class="src">Claude Code documentation: memory, skills, hooks, permissions, sandboxing, CLI reference</p>

---

# The engineering habit

> "anytime you find an agent makes a mistake, you take the time to engineer a solution"
> <small>Mitchell Hashimoto, "My AI Adoption Journey", February 2026</small>

<div class="cols">
<div>

1. The agent makes a mistake.
2. Can a program detect this mistake?
   - **Yes:** add a sensor.
   - **No:** add a guide.
3. This class of mistake is closed.

</div>
<div>

You know this habit.

| A bug in the product | A mistake of the agent |
|---|---|
| Add a regression test | Change the harness |

<div class="fix">

The harness is code. Put it under version control, review it, refactor it.

</div>

</div>
</div>

---

# What you studied is the harness

| Course topic | Its role with an agent |
|---|---|
| Requirements analysis | The prompt and the definition of done |
| Architecture: layers, hexagonal | Rules that a sensor checks |
| Design patterns | Names that a guide can use: "add a port", "this is an adapter" |
| UML | A diagram as text, in the repository, that the agent reads and updates |
| Verification and validation | The sensors |
| Way of working, conventions | Guides and skills |

<div class="fix">

A project with no tests, no architecture and no documentation has no harness. An agent in that project has no guide and no check.

</div>

---

<!-- _class: small -->

# The limits of a harness

<div class="cols">
<div>

### What a sensor cannot measure

- Is this the **right feature**? That is validation.
- Is the design **good**, or only permitted by the rules?
- Does a test state a **rule of the domain**, or does it only kill a mutant?

### What it costs

- Each step of the loop uses tokens and time.
- The agent writes faster than you read. The **review load** moves to you.

</div>
<div>

### New risks

- The agent can **weaken the check**: delete a test, lower a threshold, edit the gate. Review each change to the harness.
- The agent **runs commands on your machine**, with your permissions. Use permission rules and a sandbox.
- A green gate can make you **stop reading**. The sensors remove some errors. They do not remove your responsibility.

</div>
</div>

<div class="fix">

Use an agent where a check can decide. Stay near it where only a person can judge.

</div>

---

# Demo: renew a loan, three times

<div class="cols">
<div>

The library service can lend a book and take it back. We add the **renewal**.

- A renewal moves the due date to 14 days after the **current due date**.
- A loan can be renewed **2 times** at most.
- An **overdue** loan cannot be renewed.
- New CLI command: `renew <book>`

</div>
<div>

```text
> borrow B1 alice
Book B1 is due on 2026-12-15
> renew B1
...
```

Small, but with two traps:

- A business rule that is easy to put in the wrong layer.
- Three boundaries that a quick test does not touch.

</div>
</div>

---

# Three runs, three branches

<div class="cols3">
<div>

![Onion model with the prompt ring highlighted h:290](assets/onion-prompt-mini.svg)

**Run 1** · `run-1-prompt`
The code and a prompt

</div>
<div>

![Onion model with the context ring highlighted h:290](assets/onion-context-mini.svg)

**Run 2** · `run-2-context`
With `CLAUDE.md` and the diagram

</div>
<div>

![Onion model with the harness ring highlighted h:290](assets/onion-harness-mini.svg)

**Run 3** · `run-3-harness`
With the gate, the rules and the hooks

</div>
</div>

<div class="note">

The model is the same. The task is the same. Only the rings change.

</div>

---

<!-- _class: tight -->

# What to watch: we fill this in after the demo

| | Run 1: prompt | Run 2: context | Run 3: harness |
|---|---|---|---|
| Is the rule in the domain? | | | |
| Do the dependencies point inward? | | | |
| Are the boundaries tested? | | | |
| Is the most complex method easy to read? | | | |
| Was "done" true? | | | |
| Minutes of your attention | | | |

In run 3 only: which sensor fails first, and what does the agent do with the message?

<div class="note">

An agent is not deterministic. One run is an example, not a proof. Do the three runs again at home and compare.

</div>

---

# Summary

<div class="cols wide-left">
<div>

| Ring | It fails because | The next ring answers |
|---|---|---|
| LLM | It answers what you wrote | **Prompt** |
| Prompt | It cannot carry the project | **Context** |
| Context | It is advice, not a check | **Harness** |
| Harness | You start each task by hand | **Outer loop**: lecture 2 |

<div class="fix">

The harness is made of things that you know: tests, architecture rules, metrics, conventions.

</div>

</div>
<div>

![Onion model with seven concentric rings h:430](assets/onion.svg)

</div>
</div>

---

<!-- _class: bib -->

# Bibliography: concepts

- Anthropic. "Building effective agents". anthropic.com, 2024. https://www.anthropic.com/engineering/building-effective-agents
- Anthropic (P. Rajasekaran, E. Dixon, C. Ryan, J. Hadfield). "Effective context engineering for AI agents". anthropic.com, 2025. https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents
- M. Hashimoto. "My AI Adoption Journey". mitchellh.com, 2026. https://mitchellh.com/writing/my-ai-adoption-journey
- B. Böckeler. "Harness engineering for coding agent users". martinfowler.com, 2026. https://martinfowler.com/articles/harness-engineering.html
- A. Savoia. "Pardon My French, But This Code Is C.R.A.P. (2)". artima.com, 2007. The metric is by A. Savoia and B. Evans. https://www.artima.com/weblogs/viewpost.jsp?thread=210575
- A. Savoia. "The Code C.R.A.P. Metric Hits the Fan: Introducing the crap4j Plug-in". artima.com, 2007. https://www.artima.com/weblogs/viewpost.jsp?thread=215899

### Further reading

- S. Willison. "Context engineering". simonwillison.net, 2025. It collects the posts by T. Lütke and A. Karpathy on the name. https://simonwillison.net/2025/Jun/27/context-engineering/
- R. Lopopolo. "Harness engineering: leveraging Codex in an agent-first world". openai.com, 2026. https://openai.com/index/harness-engineering/

---

<!-- _class: bib -->

# Bibliography: tools

- Claude Code documentation, 2026. Memory: https://code.claude.com/docs/en/memory.md
- Claude Code documentation, 2026. Skills: https://code.claude.com/docs/en/skills.md
- Claude Code documentation, 2026. Hooks: https://code.claude.com/docs/en/hooks.md
- Claude Code documentation, 2026. Permissions: https://code.claude.com/docs/en/permissions.md
- Claude Code documentation, 2026. Sandboxing: https://code.claude.com/docs/en/sandboxing.md
- Claude Code documentation, 2026. Subagents: https://code.claude.com/docs/en/sub-agents.md
- Claude Code documentation, 2026. CLI reference: https://code.claude.com/docs/en/cli-reference.md
- ArchUnit. https://github.com/TNG/ArchUnit
- PIT mutation testing. https://pitest.org/quickstart/maven/
- JaCoCo coverage counters. https://www.jacoco.org/jacoco/trunk/doc/counters.html
- PMD, Java rules. https://pmd.github.io/pmd/pmd_rules_java_design.html
- Spotless. https://github.com/diffplug/spotless
- Git hooks. https://git-scm.com/docs/githooks
- The demo project of this lecture: the `demo/` folder of the course repository
