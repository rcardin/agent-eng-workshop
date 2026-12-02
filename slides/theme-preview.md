---
marp: true
theme: frappe
paginate: true
size: 16:9
---

<!-- _class: lead -->
<!-- _paginate: false -->

# Agentic Software Engineering

## Lecture 1 · The Agent: Prompt, Context, Harness

Software Engineering · Theme preview

---

# The onion

<div class="cols wide-right">
<div>

Each layer is an answer to a **failure mode** of the layer inside it.

- Prompt
- Context
- Harness
- Loop
- Software factory
- AI-native lifecycle

</div>
<div>

![h:520](assets/onion.svg)

</div>
</div>

---

# Harness engineering

<div class="cols">
<div>

<div class="fail">

**Failure mode.** The agent says "done", but the code breaks a layer rule.

</div>
<div class="fix">

**Answer.** A *sensor* that fails, and that the agent can read.

</div>

```java
@ArchTest
static final ArchRule domainIsPure =
    noClasses().that().resideInAPackage("..domain..")
        .should().dependOnClassesThat()
        .resideInAPackage("..adapter..");
```

</div>
<div>

![h:470](assets/onion-harness.svg)

</div>
</div>

<p class="src">Böckeler, "Harness engineering for coding agent users", martinfowler.com, 2026</p>

---

# Guides and sensors <span class="tag">Claude Code</span>

| Concept | Kind | Realization |
|---|---|---|
| Project conventions | Guide | `CLAUDE.md` |
| Procedures on demand | Guide | Skills |
| Layer rules | Sensor | ArchUnit test |
| Test strength | Sensor | PIT mutation score |

> "Anytime you find an agent makes a mistake, you take the time to engineer a solution."
> <small>Mitchell Hashimoto, 2026</small>

---

<!-- _class: statement -->

# An agent amplifies the engineering you already have.
