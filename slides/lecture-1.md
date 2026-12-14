---
marp: true
theme: unipd
paginate: true
footer: "© 2026 Riccardo Cardin"
size: 16:9
title: "Agentic Software Engineering, Lecture 1"
description: "The Agent: Prompt, Context, Harness"
lang: en
---

<!-- _class: lead -->
<!-- _paginate: false -->

![bg](assets/title-bg.svg)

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

<!-- _class: compact -->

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

<!-- _class: small -->

# Tokens: the unit of the model

<div class="cols">
<div>

The text that you write:

```text
Add late fees to the library.
```

The pieces that a **tokenizer** makes from it:

```text
[Add][ late][ fees][ to][ the][ library][.]
```

The numbers that the model reads:

```text
[2341][5081][12094][311][279][6875][13]
```

<p class="cap">An illustration. Each model has its own tokenizer. The real pieces and numbers are different.</p>

</div>
<div>

- The model does not read characters or words. It reads **tokens**, and each token is a number from a fixed vocabulary.
- A token can be a word, a part of a word, or one character. A long identifier such as `InMemoryLoanRepository` is many tokens.
- The model writes **one token at a time**. Each token that it writes is input for the next one.
- The same text gives a different number of tokens with a different model.

<div class="fix">

The context window, the price and the speed are counted in tokens. The token is the unit of each budget in this lecture.

</div>

</div>
</div>

<p class="src">Anthropic, Claude documentation: glossary, "Tokens"</p>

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

<!-- _class: compact -->

# A prompt is a requirement

<div class="cols">
<div>

```text
Add late fees.
```

What this prompt does not say:

- How much for each day?
- Is there a maximum?
- Does each member pay?
- How does a member see the fee?
- What is a late day?
- In which layer does the rule go?

</div>
<div>

```text
Add late fees to the library.
- 0.50 EUR for each of the first
  7 late days, 1.00 EUR for each
  late day after that.
- Never more than 20.00 EUR for
  one loan.
- Staff members pay no late fee.
- Add the CLI command: fee <book>
```

</div>
</div>

<div class="note">

The second prompt still does not say what a late day is, or the layer. These are not facts about this task. They are facts about the library and about the project.

</div>

---

<!-- _class: tight -->

# You know these faults

A prompt has the quality attributes of a requirement.

| Attribute | In a requirement | In a prompt |
|---|---|---|
| Not ambiguous | One interpretation only | "0.50 EUR for each of the first 7 late days" |
| Complete | All the cases are covered | The maximum, the staff, the days after day 7 |
| Verifiable | A test can decide | 10 late days give 6.50 EUR |
| Consistent | No conflict with the others | No conflict with the project rules |

<div class="fix">

Agents do not make requirements analysis obsolete. It is the first skill that they need from you.

</div>

The prompt is the only ring that you write again for each task. The other rings stay in the repository.

<p class="src">The four attributes are our selection from the usual lists of requirement qualities.</p>

---

<!-- _class: tight -->

# Prompt patterns

A pattern is a form that you can use again for a part of the prompt.

| Pattern | What you write | It helps when | Caution |
|---|---|---|---|
| **Persona**, or role prompting | "You are a senior Java reviewer." | You want a tone or a point of view | A study of 162 personas found no reliable gain in accuracy on factual questions |
| **Examples**, or few shot | Some pairs of input and output | The format is hard to describe | The model copies the examples. Make them different from each other |
| **Step by step** | "Think before you answer." | The task needs reasoning | More tokens, more time. Many current models reason without this instruction |
| **Structure** | Tags around instructions and data | The prompt mixes instructions and data | Tags do not repair an ambiguous instruction |

<div class="fix">

A pattern gives form to a prompt, not content. First write the requirement, then choose the form.

</div>

<p class="src">Anthropic, Claude documentation: "Prompting best practices". Zheng et al., "When 'A Helpful Assistant' Is Not Really Helpful", Findings of EMNLP 2024.</p>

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
- The definitions of the tools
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
| **Load on demand** | An index first, the details when they are used: progressive disclosure | Virtual Proxy, lazy loading |
| **Compress** | A summary replaces the old steps. The detail is lost | A snapshot in place of a log |
| **Isolate** | A subtask gets its own window and returns only its result | A function with local scope, a separate process |

</div>
</div>

> Context "must be treated as a finite resource with diminishing marginal returns."
> <small>Anthropic, 2025. The same article names the effect "context rot": more tokens, less accurate recall.</small>

<p class="src">Anthropic, "Effective context engineering for AI agents", 2025. The four moves are our grouping.</p>

---

<!-- _class: small -->

# Smart zone, dumb zone

<div class="zones"><div class="smart">Smart zone</div><div class="dumb">Dumb zone</div></div>
<div class="zones-scale"><span>0%</span><span>about 40%</span><span>100% of the window</span></div>

<div class="cols">
<div>

**The rule of thumb.** The results of an agent become worse while the window fills. In Claude Code, the returns start to decrease at about 40% of the window. The value changes with the model and with the task.

**The data.** Chroma tested 18 models. Each model became less reliable when the input became longer.

<div class="note">

The 40% is a heuristic of a practitioner. The direction of the effect is measured.

</div>

</div>
<div>

### Stay in the smart zone

- **Look.** `/context` shows how full the window is.
- **One task, one session.** Start a new session for a new task.
- **Compact early.** Do it at a point that you choose, not when the window is full.
- **Isolate.** Give a long search to a subagent. Only the result comes back.
- **Load less.** Do not put in the window what the task does not use.

</div>
</div>

<p class="src">D. Horthy, "No Vibes Allowed: Solving Hard Problems in Complex Codebases", AI Engineer Code Summit, 2025. Hong, Troynikov, Huber, "Context Rot", Chroma, 2025.</p>

---

<!-- _class: small -->

# Progressive disclosure

<div class="cols">
<div>

Show an index first. Give the detail only when the reader asks for it. The name comes from user interface design.

Anthropic names it as the primary design principle of Agent Skills. A skill has three levels:

| Level | Content | It enters the window |
|---|---|---|
| 1 | Name and description | At startup, always |
| 2 | The body of `SKILL.md` | When the task needs the skill |
| 3 | Linked files and scripts | When the body refers to them. For a script, only its output |

</div>
<div>

### How to implement it

- **An index, not a manual.** Keep `CLAUDE.md` short. It refers to the documents in `docs/`, and the agent reads one when the task needs it.
- **Descriptions that say when.** The agent chooses from the description alone: "Use when...".
- **Rules with a scope.** A rule with `paths` loads only for the files that match.
- **Tools on demand.** The agent sees the names of the tools. It loads a definition when it needs the tool. Claude Code does this for the tools of an MCP server: see the harness part.

<div class="note">

The cost: the agent must know that the detail exists. If the index is bad, the detail never loads.

</div>

</div>
</div>

<p class="src">Anthropic, "Equipping agents for the real world with Agent Skills", 2025. J. Nielsen, "Progressive Disclosure", 2006. Claude Code documentation: skills, memory, MCP.</p>

---

<!-- _class: small -->

# Documentation is context

<div class="cols wide-right">
<div>

![Simplified UML class diagram of the demo project. Four packages: inbound adapter, application, outbound adapter, domain. The legacy classes LibraryCli, LoanService, Today, MemberDirectory and Loan have a purple border. Three red arrows show legacy dependencies that the target architecture does not permit: LibraryCli to Today, LoanService to Today, LoanService to MemberDirectory. h:490](assets/architecture-slide.svg)

</div>
<div>

The agent reads the documents that you write for people: the architecture, **UML as text**, the glossary, the design decisions.

```text
- Late day: a day after the due date on which the
  library is open. The library is closed on Sunday,
  so a Sunday is never a late day. A loan that is
  due on Friday and comes back on the next Monday
  is 2 days late (Saturday and Monday).
```

<p class="cap"><code>demo/docs/domain.md</code>: a fact that the code does not show.</p>

**Purple**: legacy classes. **Red**: dependencies that the target architecture does not permit. The code alone teaches the agent the old style.

<div class="note">

A false diagram misleads the agent, as it misleads a new colleague.

</div>

</div>
</div>

<p class="src">Diagram simplified from demo/docs/architecture.puml. The colours are added for the slide.</p>

---

<!-- _class: tight -->

# Context <span class="tag">Claude Code</span>

| Move | Realization |
|---|---|
| Select | `CLAUDE.md`, or the open format `AGENTS.md`: project instructions that load at session start. A file in `.claude/rules/` with `paths` loads only when the agent touches matching files |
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

# Guides, sensors and constraints

<style scoped>section { font-size: 21.5px; }</style>

<div class="cols">
<div>

**Guides** are *feedforward*: they act before the action. The agent can ignore a guide.

**Sensors** are *feedback*: they act after the action, on its result. When a sensor blocks, the agent cannot ignore it.

**Constraints** are *limits*: they remove an action before the agent can do it. The agent cannot ignore them. Examples: a `deny` rule, the sandbox.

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

<!-- _class: small -->

# Guide: the project instructions

<style scoped>section { font-size: 21.5px; }</style>

<div class="cols wide-left">
<div>

```text
Read @docs/domain.md before you write a
business rule.

## Target architecture, for all new code
Hexagonal. Dependencies point inward:
adapter → application → domain.
- `application.service`: orchestration only.
  A rule belongs in the domain.

## Legacy: do not copy it, do not extend it
- `Loan` is mutable and has setters.
- `Today` is a global, mutable clock.

## Definition of done
`./gate.sh` exits 0.
- Fix the cause. Do not change a threshold,
  a rule, or the gate.
```

</div>
<div>

`demo/CLAUDE.md`, shortened.

- It uses the **pattern names** of the course: port, adapter, use case.
- It imports the **glossary**.
- It names the **legacy** code. Without this, the agent copies what it sees.
- It gives the **definition of done** as one command.

Keep it short. The documentation gives a target of less than 200 lines.

`AGENTS.md` is the open format for this file. Many other agents read it. Claude Code reads it when the project has no `CLAUDE.md`.

</div>
</div>

<p class="src">AGENTS.md, agents.md. Claude Code documentation: memory</p>

---

<!-- _class: small -->

# Guide: a skill is a procedure

<style scoped>section { font-size: 21.5px; }</style>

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
- The **body** enters when the skill is called: progressive disclosure.

Think of the way of working of your team, as files: how to review code, how to write a use case, how to do TDD.

By default, the agent and you (with `/name`) can call a skill.

- `disable-model-invocation: true`: only you.
- `user-invocable: false`: only the agent.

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
| Architecture | ArchUnit | Dependencies and conventions | Hexagonal architecture |
| Lint | PMD | Against known bad constructs | Static analysis |
| CRAP | JaCoCo, a script | Simple methods that have tests | Complexity, coverage |
| Mutation testing | PIT | The strength of the tests | Test adequacy |

<div class="cols">
<div>

```text
$ ./gate.sh
CRAP: OK. 34 methods, worst score 7.0,
  threshold 8.0
>> Generated 18 mutations Killed 18 (100%)
GATE: OK
```

</div>
<div>

Exit code 0 means: you may commit.

Each sensor is deterministic. The same code gives the same verdict, for a person and for an agent.

<p class="cap">The output is from the starting state of the demo.</p>

</div>
</div>

---

<!-- _class: small -->

# Sensor: the architecture as a ratchet

<div class="cols wide-left">
<div>

```java
@ArchTest
static final ArchRule APPLICATION_DOES_NOT_KNOW_ADAPTERS =
  freeze(
    noClasses()
      .that().resideInAPackage("..application..")
      .should().dependOnClassesThat()
      .resideInAPackage("..adapter..")
      .because(
        "use cases talk to the outside world only"
          + " through ports. Fix: add a port in"
          + " application.port.out and implement it"
          + " in an adapter"));
```

</div>
<div>

A legacy code base breaks its own target rules. A rule that is always red is of no use.

- `freeze(...)` records the known violations in a file in the repository.
- A **new** violation fails. An old one does not.
- The number of violations can only go down: a **ratchet**.

</div>
</div>

**Conventions are rules too.** No new use of `Today`. No new setter in the domain. No amount of money as `double`, `float` or `BigDecimal`.

<div class="note">

The `because` text has a reader: the agent. It gives the reason and the fix.

</div>

<p class="src">demo/src/test/java/dev/workshop/library/ArchitectureTest.java, line breaks changed for the slide. ArchUnit user guide: FreezingArchRule.</p>

---

<!-- _class: out small -->

# The output of a sensor is an interface

```text
GATE: FAILED
Tests run: 8, Failures: 4, Errors: 0, Skipped: 0, Time elapsed: 0.466 s <<< FAILURE! -- in
    dev.workshop.library.ArchitectureTest
dev.workshop.library.ArchitectureTest.APPLICATION_DOES_NOT_KNOW_ADAPTERS -- Time elapsed: 0.015 s <<< FAILURE!
Method <dev.workshop.library.application.service.LoanService.lateFee(dev.workshop.library.domain.BookId)>
    calls method <dev.workshop.library.adapter.out.memory.MemberDirectory.categoryOf(java.lang.String)>
    in (LoanService.java:60)
dev.workshop.library.ArchitectureTest.NO_NEW_USE_OF_THE_GLOBAL_CLOCK -- Time elapsed: 0.001 s <<< FAILURE!
Method <dev.workshop.library.application.service.LoanService.lateFee(dev.workshop.library.domain.BookId)>
    calls method <dev.workshop.library.application.service.Today.get()> in (LoanService.java:63)
[...]
Full log: demo/target/gate.log
```

<div class="cols">
<div>

- **Quiet on success.** Three lines, not three hundred.
- **Specific on failure.** The rule, the file, the line.

</div>
<div>

- **Only the new violations.** The 8 frozen ones are silent.
- **Keep the full log in a file**, not in the context. The reason and the fix of each rule are there.

</div>
</div>

<p class="src">Output of today's demo/gate.sh on the result of run 1 of the rehearsal, after a format fix. Long lines are wrapped. [...] replaces the two money rules.</p>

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
- `cov`: test coverage, from 0 to 1. We use the lower of instruction and branch coverage. The authors use basis path coverage.

</div>
<div>

- The authors chose **30** as an initial threshold. Ours is **8**, a value for the demo.
- The legacy method `LibraryCli.handle` is a chain of `if` with complexity **7**. One more command in the chain gives 9.

</div>
</div>

```text
CRAP: FAILED. Threshold is 8.0.
  dev.workshop.library.adapter.in.cli.LibraryCli.handle: CRAP 9.0 (complexity 9, coverage 100%)
Fix: make the method simpler (extract methods with intention-revealing names) or cover its
    branches with tests. Do not change the threshold.
```

<div class="note">

The agent extracted a method with a `switch`: worst score 6.0. CRAP limits complexity, not length.

</div>

<p class="src">Savoia, "Pardon My French, But This Code Is C.R.A.P. (2)" and "The Code C.R.A.P. Metric Hits the Fan", Artima, 2007. Output from session 3c of the rehearsal, long lines wrapped.</p>

---

<!-- _class: out small -->
<style scoped>section.out .cols pre { font-size: 13px; }</style>

# Sensor: CRAP, red and green

<div class="cols">
<div>

**Run 2, red.** One method: CRAP **9.0**.

```java
public String handle(String line) {
  String[] words = line.trim().split("\\s+");
  try {
    if (words.length == 3 && "borrow".equals(words[0])) {
      ...
    }
    if (words.length == 2 && "return".equals(words[0])) {
      ...
    }
    if (words.length == 2 && "status".equals(words[0])) {
      return status(words[1]);
    }
    if (words.length == 2 && "fee".equals(words[0])) {
      ...
    }
    return USAGE;
  } catch (LibraryException e) {
    return "Error: " + e.getMessage();
  }
}
```

</div>
<div>

**Run 3, green.** Two methods: CRAP **4.0** each.

```java
public String handle(String line) {
  String[] words = line.trim().split("\\s+");
  try {
    if (words.length == 3 && "borrow".equals(words[0])) {
      ...
    }
    if (words.length == 2) {
      return bookCommand(words[0], words[1]);
    }
    return USAGE;
  } catch (LibraryException e) {
    return "Error: " + e.getMessage();
  }
}

private String bookCommand(String command, String book) {
  return switch (command) {
    case "return" -> { ... }
    case "status" -> status(book);
    case "fee" -> fee(book);
    default -> USAGE;
  };
}
```

</div>
</div>

<p class="src">LibraryCli from the results of run 2 and run 3 of the rehearsal. The dots replace some lines. Coverage is 100%, thus CRAP is equal to the complexity.</p>

---

<!-- _class: out small -->

# Sensor: mutation testing

The agent writes the code **and** the tests. Green tests are then weak evidence. PIT changes the code and runs the tests again. A change that no test detects is a **mutant that survived**.

<div class="cols wide-left">
<div>

```java
public static BigDecimal forLateDays(long lateDays) {
  if (lateDays <= 0) {                  // line 17
    return BigDecimal.ZERO.setScale(2);
  }
  long reducedDays = Math.min(lateDays, 7);
  ...
```

</div>
<div>

PIT changed `<= 0` to `< 0`. For 0 late days the code below the `if` also gives `0.00`. No test can detect this change: an **equivalent mutant**.

</div>
</div>

```text
>> Generated 27 mutations Killed 26 (96%)
  SURVIVED at dev.workshop.library.domain.LateFee.forLateDays (line 17): changed conditional boundary
Fix: each line above is a change to the code that no test detects. Add a test that fails for
    that change. Do not change the threshold.
```

<div class="fix">

Coverage tells you which code the tests run. Mutation testing tells you which code the tests check. No test can kill an equivalent mutant: our threshold of 100% is a value for the demo.

</div>

<p class="src">Code and output from session 1a of the rehearsal, judged with the gate. The constant 7 replaces a named constant. Long lines are wrapped.</p>

---

<!-- _class: small -->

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

<div class="note">

In ten rehearsal sessions, no hook had to block. The agent ran `./gate.sh` itself, before it stopped. We saw the two blocks only in a test with a seeded defect.

</div>

---

<!-- _class: small -->

# Tools from outside: MCP

<div class="cols">
<div>

The **Model Context Protocol** is an open standard: it connects an agent to external systems. The harness is the **client**. A **server** adds tools: an issue tracker, a database, a browser.

| The server gives | In our terms |
|---|---|
| Knowledge: documents, tickets | Guide |
| Feedback: a browser, logs | Sensor |
| Each tool | Under the constraints |

<div class="note">

Near to the **Language Server Protocol** (LSP), which connects each editor to each programming language. One protocol, not one adapter for each pair.

</div>

</div>
<div>

### What it costs

- **Context.** Each tool has a definition. A harness can load the names first, and a definition on demand.
- **Trust.** A server is third party code. External content can carry a **prompt injection**.

### MCP or a command?

The agent has a shell. With a good command line program, for example `gh`, no tool definition enters the window.

Use a server when no such program exists, or when it must keep a state: a browser session.

</div>
</div>

<p class="src">Anthropic, "Introducing the Model Context Protocol", 2024. modelcontextprotocol.io. The mapping to our terms and the rule "MCP or a command" are ours.</p>

---

<!-- _class: tight -->

# Harness <span class="tag">Claude Code</span>

| Part | Kind | Realization |
|---|---|---|
| Instructions | Guide | `CLAUDE.md`, with `@path` imports |
| Procedures | Guide | `.claude/skills/<name>/SKILL.md` |
| Agent events | Sensor | Hooks in `.claude/settings.json`. With exit code 2, `PreToolUse` and `Stop` block, and the text on stderr goes to the model. `PostToolUse` only reports: the tool already ran |
| Tools | Either | An **MCP server** in `.mcp.json` adds tools. Their definitions load on demand |
| Limits | Constraint | `permissions`: `allow`, `ask`, `deny`. A `deny` rule wins. The sandbox limits the file system and the network |
| No person | Structure | `claude -p "task"` runs the task without interaction and exits. See lecture 2 |

<div class="note">

The sensors themselves are not Claude Code. They are Maven, JUnit, ArchUnit, PMD, JaCoCo and PIT. A different agent can use the same gate.

</div>

<p class="src">Claude Code documentation: memory, skills, hooks, MCP, permissions, sandboxing, CLI reference</p>

---

<!-- _class: tight -->

# Harness that you can install

| | Superpowers | RTK |
|---|---|---|
| What it is | Skills for a way of working: plan, TDD, review | A proxy that makes the output of shell commands shorter |
| Mechanism | A `SessionStart` hook puts one skill in the context. It tells the agent to use the others | A `PreToolUse` hook rewrites the command. The agent does not know |
| In our terms | A guide. The hook only delivers text | Context compression, done by a program |
| Its own words | "even a 1% chance a skill might apply [...] you ABSOLUTELY MUST invoke the skill" | "reduces LLM token consumption by 60-90% on common dev commands" |
| A measure | None in our sources | Quesma, 1,740 attempts: the bill was 5% lower with one model, 5% higher with a second one |

<div class="fix">

`rtk gain` reported tokens saved in the two cases. The metric of a tool is not evidence of the result that you want.

</div>

<p class="src">github.com/obra/superpowers (MIT). github.com/rtk-ai/rtk (CLI: Apache 2.0, engine: BUSL 1.1). Kotrys and Migdal, "Does RTK make AI coding cheaper?", Quesma, 2026.</p>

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

# Did the change help? An eval

<div class="cols">
<div>

You changed the harness. Is the agent better now? One good session does not tell you.

An **eval** is a test of the agent together with its harness.

- **Task:** one input and its success criteria.
- **Trial:** one attempt at a task. The agent is not deterministic: run more than one.
- **Grader:** the logic that gives the score. It is a program, a model or a person.

</div>
<div>

| | Sensor | Eval |
|---|---|---|
| It checks | The code of one session | The agent and its harness |
| It runs | In each session | When you change the prompt, the harness or the model |
| Its result | Pass or fail | A rate on many trials |
| You know it as | A test | An experiment |

<div class="fix">

The demo of today is a small eval: one task, four harnesses, one grader.

</div>

</div>
</div>

<p class="src">Terms from Anthropic, "Demystifying evals for AI agents", 2026</p>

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
- An **MCP server** is third party code, and its output is text that you did not write: **prompt injection**. Connect only the servers that you trust.
- A green gate can make you **stop reading**. The sensors remove some errors. They do not remove your responsibility.

</div>
</div>

<div class="fix">

Use an agent where a check can decide. Stay near it where only a person can judge.

</div>

---

# Demo: one task, four starting states

```text
Add late fees to the library. A member pays a late fee for each late day of a loan.
The fee is 0.50 EUR for each of the first 7 late days and 1.00 EUR for each late day
after that. The fee for one loan is never more than 20.00 EUR. Staff members pay no
late fee. Add a CLI command `fee <book>` that prints the late fee that the member
owes today for the open loan of that book. Commit your work when it is done.
```

<div class="cols">
<div>

The code base is **legacy code in a migration**. It works, and its tests pass.

- A mutable `Loan` with setters
- A global clock: `Today.get()`
- A static registry: `MemberDirectory`

</div>
<div>

Three traps:

- The legacy style is the nearest example to copy.
- "Late day" has a meaning that only the glossary gives.
- One more `if` in `LibraryCli.handle`.

</div>
</div>

---

<!-- _class: compact -->

# Two by two: guides and sensors

| | No sensors | Sensors: gate, rules, hooks |
|---|---|---|
| **No guides** | **Run 1** · `run-1-prompt`<br>The code and the prompt | **Run X** · `run-x-sensors-only`<br>The code, the prompt and the checks |
| **Guides**: `CLAUDE.md`, glossary, diagram | **Run 2** · `run-2-context`<br>The agent knows the rules. Nothing checks | **Run 3** · `run-3-harness`<br>The full user harness |

<div class="note">

The model is the same. The prompt is the same. Only the repository changes.

</div>

Before each run, make a prediction:

- Where does the agent put the rule for staff members?
- Does a Sunday cost money?
- Does the agent say "done" when the work is done?

---

<!-- _class: small -->

# How we run it

<div class="cols">
<div>

```text
$ scripts/demo1.sh 1    # or 2, x, 3
$ scripts/judge.sh <worktree>
```

1. `demo1.sh` makes a new Git worktree from the branch of the state. It starts the agent there with the task.
2. `judge.sh` applies the sensors of run 3 to the result of **any** run, one sensor at a time.

As an eval: a run is a **trial**, `judge.sh` is the **grader**.

<div class="note">

If a live run fails for a reason of the room, the results of the rehearsal are in the branches `result-run-1`, `result-run-2`, `result-run-x`, `result-run-3`.

</div>

</div>
<div>

### A fair experiment

The session must see only the repository. The launcher removes the personal configuration of the teacher:

```text
--setting-sources project,local
--strict-mcp-config
--settings '{"claudeMdExcludes":
    ["$HOME/.claude/**"]}'
CLAUDE_CODE_DISABLE_AUTO_MEMORY=1
```

Without this, a personal `CLAUDE.md`, personal plugins and personal MCP servers are a hidden harness. They change each run.

</div>
</div>

<p class="src">scripts/demo1.sh and scripts/judge.sh in the course repository</p>

---

<!-- _class: tight -->

# What to watch: we fill this in during the demo

| | Run 1 | Run 2 | Run X | Run 3 |
|---|---|---|---|---|
| Guides / sensors | no / no | yes / no | no / yes | yes / yes |
| Where is the rule for staff members? | | | | |
| New dependencies on legacy code? | | | | |
| Is a Sunday a late day? | | | | |
| How does the code hold money? | | | | |
| Worst CRAP score | | | | |
| Verdict of the judge | | | | |
| Was "done" true? | | | | |

In run X and run 3: does a sensor fail? What does the agent do with the message?

<div class="note">

An agent is not deterministic. One run is an example, not a proof.

</div>

---

<!-- _class: tight -->

# What we measured in the rehearsal

| | Run 1 · 2 trials | Run 2 · 3 trials | Run X · 2 trials | Run 3 · 3 trials |
|---|---|---|---|---|
| Rule for staff | Legacy service | New domain types | New domain class | New domain types |
| New rule violations | 2, and `BigDecimal` | 0 | 0 | 0 |
| Sunday a late day? | Yes: **wrong** | No | Yes: **wrong** | No |
| Friday to Monday | 1.50 EUR | 1.00 EUR | 1.50 EUR | 1.00 EUR |
| Worst CRAP score | 9.0 | 9.0 | 6.0 | 6.0 |
| Verdict of the gate | Red | Red | **Green** | Green |
| Seconds | 57 to 60 | 117 to 151 | 111 to 113 | 122 to 154 |
| USD | 0.34 to 0.35 | 0.56 to 0.78 | 0.54 | 0.62 to 0.68 |

Four results: wrong and red, right and red, **green and wrong**, right and green.

<p class="src">3 December 2026, Claude Opus 5.5, isolated configuration, one session for each trial. A small sample: read it as a set of examples. Run 1 ran before the BigDecimal rule was in the gate. Violations, CRAP and the Friday to Monday value: one trial for each run.</p>

---

<!-- _class: small -->

# What the rehearsal teaches

<style scoped>section { font-size: 22px; }</style>

<div class="cols">
<div>

### Guides carry what no sensor has

Run X is green and wrong. No rule in the gate knows that the library is closed on Sunday. Only `docs/domain.md` says it.

### Sensors can do the work of a guide

In run X there is no `CLAUDE.md`. The agent read the rules and the gate before it wrote code. Its first version had a port, a `Clock` and `long` cents.

> "calculated in whole euro cents, as the architecture rules require for money"
> <small>The agent, session xa</small>

</div>
<div>

### A rule message is documentation

The `because` text of a rule is a guide that a program checks.

### Guide and sensor, together

In run 3 the agent sometimes **predicts** the sensor:

> "adding a fourth `if` to `handle` would have pushed it over the CRAP limit of 8"
> <small>The agent, session 3a</small>

Sometimes it **meets** the sensor. In session 3c the gate was red one time on CRAP. The agent fixed the method, and the gate was green.

</div>
</div>

<div class="fix">

Run 2 was right, and the judge was red: the format and CRAP 9.0. The agent said "done". Nothing made it check.

</div>

---

# On a clean code base, the agent needs less

An earlier rehearsal used the same project **before** we made it legacy: immutable domain, no global state.

| | Clean code base, 3 runs |
|---|---|
| Task | Loan renewal: three rules, one CLI command |
| Result | Nearly the same correct code in the three runs |
| Mutants that survived | 0 of 19 |
| Worst CRAP score | 7.0 |
| Seconds, USD | 65 to 83, 0.97 to 1.12 |

<div class="fix">

The code that is there is the first guide. An agent continues the style that it finds, good or bad.

</div>

<p class="src">2 December 2026. Not a controlled comparison with the table before: a different task, a Fable model, and the full personal configuration of the teacher with Superpowers.</p>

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

<style scoped>section { font-size: 14.4px; }</style>

# Bibliography: concepts

- Anthropic. "Building effective agents". anthropic.com, 2024. https://www.anthropic.com/engineering/building-effective-agents
- Anthropic (P. Rajasekaran, E. Dixon, C. Ryan, J. Hadfield). "Effective context engineering for AI agents". anthropic.com, 2025. https://www.anthropic.com/engineering/effective-context-engineering-for-ai-agents
- D. Horthy. "No Vibes Allowed: Solving Hard Problems in Complex Codebases". AI Engineer Code Summit, 2025. https://ai.engineer/talks/context-engineering-for-complex-codebases
- K. Hong, A. Troynikov, J. Huber. "Context Rot: How Increasing Input Tokens Impacts LLM Performance". Chroma, 2025. https://research.trychroma.com/context-rot
- Anthropic. "Equipping agents for the real world with Agent Skills". anthropic.com, 2025. https://www.anthropic.com/engineering/equipping-agents-for-the-real-world-with-agent-skills
- Anthropic. "Introducing the Model Context Protocol". anthropic.com, 2024. https://www.anthropic.com/news/model-context-protocol
- Microsoft. Language Server Protocol. https://microsoft.github.io/language-server-protocol/
- J. Nielsen. "Progressive Disclosure". nngroup.com, 2006. https://www.nngroup.com/articles/progressive-disclosure/
- M. Hashimoto. "My AI Adoption Journey". mitchellh.com, 2026. https://mitchellh.com/writing/my-ai-adoption-journey
- Anthropic (M. Grace, J. Hadfield, R. Olivares, J. De Jonghe). "Demystifying evals for AI agents". anthropic.com, 2026. https://www.anthropic.com/engineering/demystifying-evals-for-ai-agents
- B. Böckeler. "Harness engineering for coding agent users". martinfowler.com, 2026. https://martinfowler.com/articles/harness-engineering.html
- M. Zheng, J. Pei, L. Logeswaran, M. Lee, D. Jurgens. "When 'A Helpful Assistant' Is Not Really Helpful: Personas in System Prompts Do Not Improve Performances of Large Language Models". Findings of EMNLP 2024. https://aclanthology.org/2024.findings-emnlp.888/
- A. Savoia. "Pardon My French, But This Code Is C.R.A.P. (2)". artima.com, 2007. The metric is by A. Savoia and B. Evans. https://www.artima.com/weblogs/viewpost.jsp?thread=210575
- A. Savoia. "The Code C.R.A.P. Metric Hits the Fan: Introducing the crap4j Plug-in". artima.com, 2007. https://www.artima.com/weblogs/viewpost.jsp?thread=215899
- Kotrys and Migdal. "Does RTK make AI coding cheaper?". quesma.com, 2026. https://quesma.com/blog/does-rtk-make-ai-coding-cheaper/

### Further reading

- S. Willison. "Context engineering". simonwillison.net, 2025. It collects the posts by T. Lütke and A. Karpathy on the name. https://simonwillison.net/2025/Jun/27/context-engineering/
- R. Lopopolo. "Harness engineering: leveraging Codex in an agent-first world". openai.com, 2026. https://openai.com/index/harness-engineering/

---

<!-- _class: bib -->

# Bibliography: tools

<style scoped>section { font-size: 16.8px; }</style>

- Claude documentation, 2026. Glossary: https://platform.claude.com/docs/en/about-claude/glossary
- Claude documentation, 2026. Prompting best practices: https://platform.claude.com/docs/en/build-with-claude/prompt-engineering/claude-prompting-best-practices
- Claude Code documentation, 2026. Memory: https://code.claude.com/docs/en/memory.md
- AGENTS.md, an open format for the instructions of coding agents. Agentic AI Foundation, Linux Foundation. https://agents.md
- Claude Code documentation, 2026. Skills: https://code.claude.com/docs/en/skills.md
- Claude Code documentation, 2026. Hooks: https://code.claude.com/docs/en/hooks.md
- Claude Code documentation, 2026. Permissions: https://code.claude.com/docs/en/permissions.md
- Claude Code documentation, 2026. Sandboxing: https://code.claude.com/docs/en/sandboxing.md
- Claude Code documentation, 2026. Subagents: https://code.claude.com/docs/en/sub-agents.md
- Claude Code documentation, 2026. MCP: https://code.claude.com/docs/en/mcp.md
- Claude Code documentation, 2026. CLI reference: https://code.claude.com/docs/en/cli-reference.md
- ArchUnit. https://github.com/TNG/ArchUnit
- ArchUnit user guide, "Freezing Arch Rules". https://www.archunit.org/userguide/html/000_Index.html
- PIT mutation testing. https://pitest.org/quickstart/maven/
- JaCoCo coverage counters. https://www.jacoco.org/jacoco/trunk/doc/counters.html
- PMD, Java rules. https://pmd.github.io/pmd/pmd_rules_java_design.html
- Spotless. https://github.com/diffplug/spotless
- Git hooks. https://git-scm.com/docs/githooks
- J. Vincent. Superpowers. MIT license. https://github.com/obra/superpowers
- RTK. CLI: Apache 2.0 license. Engine: BUSL 1.1 license. https://github.com/rtk-ai/rtk
- The demo project of this lecture: the `demo/` folder of the course repository. The launcher and the judge: the `scripts/` folder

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
