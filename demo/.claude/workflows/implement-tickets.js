export const meta = {
  name: 'implement-tickets',
  description: 'Implement the open ready-for-agent tickets, one fresh agent for each ticket, with a layered review, then open a pull request',
  whenToUse: 'After /to-tickets, on a feature branch, when the tickets are on GitHub with the label ready-for-agent.',
  phases: [
    { title: 'Queue', detail: 'read the tickets and their blockers' },
    { title: 'Implement', detail: 'one fresh agent for each ticket' },
    { title: 'Review', detail: 'three reviewers at the same time, one lens each' },
    { title: 'Refute', detail: 'one skeptic tries to refute each finding' },
    { title: 'Fix', detail: 'one fresh agent for each finding that holds' },
    { title: 'Gate', detail: 'an independent run of the gate' },
    { title: 'Pull request', detail: 'push the branch, open the pull request' },
  ],
}

const TICKETS = {
  type: 'object',
  properties: {
    tickets: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          number: { type: 'integer' },
          title: { type: 'string' },
          blockedBy: { type: 'array', items: { type: 'integer' } },
          committed: { type: 'boolean' },
        },
        required: ['number', 'title', 'blockedBy', 'committed'],
      },
    },
  },
  required: ['tickets'],
}
const WORK = {
  type: 'object',
  properties: { committed: { type: 'boolean' }, base: { type: 'string' }, summary: { type: 'string' } },
  required: ['committed', 'base', 'summary'],
}
const FINDINGS = {
  type: 'object',
  properties: {
    findings: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          title: { type: 'string' },
          where: { type: 'string' },
          evidence: { type: 'string' },
        },
        required: ['title', 'where', 'evidence'],
      },
    },
  },
  required: ['findings'],
}
const FIX = {
  type: 'object',
  properties: { committed: { type: 'boolean' }, summary: { type: 'string' } },
  required: ['committed', 'summary'],
}
const GATE = {
  type: 'object',
  properties: { green: { type: 'boolean' }, lastLines: { type: 'string' } },
  required: ['green', 'lastLines'],
}
const PR = { type: 'object', properties: { url: { type: 'string' } }, required: ['url'] }

// Each reviewer has one lens. Different lenses miss different things.
const READ_ONLY =
  'Do not change or create any file, and do not run the build: other reviewers read this folder at the same time. ' +
  'Report only a defect that you can show in the code. For each finding give a short title, the file and line, ' +
  'and the evidence. An empty list is a good answer.'
const LENSES = [
  {
    key: 'spec',
    prompt:
      'Lens: the spec. Read the issue with `gh issue view`, and its parent spec issue if it names one. ' +
      'For each acceptance criterion find the code that implements it and the test that decides it. ' +
      'A finding is a criterion with no code, a criterion with no test, or code that does something that the ticket did not ask for.',
  },
  {
    key: 'standards',
    prompt:
      'Lens: the standards of this repository. They are in `CLAUDE.md`, `docs/domain.md` and `docs/architecture.puml`. ' +
      'A finding is new code that breaks a written rule, or new code that copies the legacy style. ' +
      'Leave out what the gate already checks: format, PMD, CRAP, the architecture rules, mutation score.',
  },
  {
    key: 'adversary',
    prompt:
      'Lens: the adversary. Try to break the change. Read `docs/domain.md` first. ' +
      'Look for an input, a date, a state or an order of calls for which the behaviour is wrong against ' +
      'the rules of the domain or against the ticket, and that no test covers. A finding names that case and the wrong result.',
  },
]

const leftForThePerson = []

// Find, then refute. The reviewers run at the same time and change no file. One skeptic reads all
// their findings: a finding that is false makes a fixer change code that is correct.
async function review(ticket, base, round) {
  const reports = await parallel(
    LENSES.map((lens) => () =>
      agent(
        `Review the change for GitHub issue #${ticket.number} ("${ticket.title}"): \`git diff ${base}..HEAD\`. ` +
          `${lens.prompt} ${READ_ONLY}`,
        { label: `review #${ticket.number} ${lens.key} (${round})`, phase: 'Review', schema: FINDINGS },
      ),
    ),
  )
  const found = reports.filter(Boolean).flatMap((r) => r.findings)
  if (reports.some((r) => !r)) log(`#${ticket.number}: a reviewer gave no answer in review ${round}.`)
  if (found.length === 0) return []

  const verdict = await agent(
    `Reviewers found these possible defects in the change for GitHub issue #${ticket.number} ` +
      `(\`git diff ${base}..HEAD\`):\n${JSON.stringify(found, null, 2)}\n` +
      'Your job is to refute them. Merge the findings that say the same thing. For each one read the code and ' +
      'try to show that it is wrong, that the ticket does not ask for it, or that a test already covers it. ' +
      'You can run a test, or write a temporary test, to decide. Remove it after: `git status` must be clean when you end. ' +
      'Return only the findings that you could not refute, with the evidence that holds. ' +
      'If you are not sure, the finding does not hold.',
    { label: `refute #${ticket.number} (${round})`, phase: 'Refute', schema: FINDINGS },
  )
  if (!verdict) {
    // No fixer gets a finding that the skeptic did not check: the person gets it, with a mark.
    log(`#${ticket.number}: the skeptic gave no answer in review ${round}. The findings go in the pull request, not verified.`)
    leftForThePerson.push(...found.map((f) => ({ ticket: ticket.number, verified: false, ...f })))
    return []
  }
  log(`#${ticket.number}, review ${round}: ${found.length} found, ${verdict.findings.length} hold.`)
  return verdict.findings
}

phase('Queue')
const queue = await agent(
  'List the open GitHub issues of this repository that have the label `ready-for-agent`. ' +
    'For each one give its number, its title and the numbers of the issues that block it ' +
    '(native dependencies, or a "Blocked by" section in the body). Leave out a spec: an issue that ' +
    'is the parent of other issues is not a ticket. For each ticket say if the current branch already ' +
    'has a commit for it: `git log main..HEAD` shows a message with "Refs #<number>". Do not change anything.',
  { label: 'read the queue', phase: 'Queue', schema: TICKETS, effort: 'low' },
)

// The control flow is plain code, not a model decision: take the first ticket with no open blocker.
// The state of the loop is in Git and in the tracker, not in a context window: a second run goes on
// from the first ticket that has no commit. A ticket that has a commit is not reviewed again.
const open = new Map(queue.tickets.filter((t) => !t.committed).map((t) => [t.number, t]))
const done = queue.tickets.filter((t) => t.committed).map((t) => t.number)
const before = done.length
let stopped = false
const MAX_TICKETS = 6
const MAX_REVIEWS = 2 // find, fix, check again. What the second review finds goes to the person.

while (open.size > 0 && done.length - before < MAX_TICKETS) {
  const next = [...open.values()]
    .sort((a, b) => a.number - b.number)
    .find((t) => t.blockedBy.every((b) => !open.has(b)))
  if (!next) {
    log(`Stop: ${open.size} tickets are blocked by tickets that are not in the queue.`)
    break
  }

  const work = await agent(
    `Implement GitHub issue #${next.number} ("${next.title}") on the current branch. ` +
      'Before you change a file, note the commit of `git rev-parse HEAD`: return it as `base`. ' +
      'Read the file `.claude/skills/implement/SKILL.md` and follow it, with one change: ' +
      'do not call the `code-review` skill at the end, because other agents review your work after you. ' +
      'The seams for the tests are agreed: the use case ports in `application.port.in` and the CLI. ' +
      'Read the parent spec issue if the ticket names one. Do only this ticket. ' +
      `Put "Refs #${next.number}" in each commit message. Do not push and do not close the issue.`,
    { label: `implement #${next.number}`, phase: 'Implement', schema: WORK },
  )
  if (!work || !work.committed) {
    log(`Stop at #${next.number}: nothing was committed. A person must look.`)
    stopped = true
    break
  }

  // Layered review: find, refute, fix, check again. The number of reviews has a limit, because a
  // reviewer can always find one more thing.
  let findings = []
  for (let round = 1; round <= MAX_REVIEWS; round++) {
    findings = await review(next, work.base, round)
    if (findings.length === 0 || round === MAX_REVIEWS) break
    // The fixers change the same folder, thus they run one after the other.
    for (const finding of findings) {
      const fix = await agent(
        `A review of the change for GitHub issue #${next.number} found this defect:\n` +
          `${JSON.stringify(finding, null, 2)}\n` +
          'Fix only this defect. First write a test that fails because of it, then change the code. ' +
          'Do not change a threshold, a rule, or the gate. ' +
          `Commit with "Refs #${next.number}" in the message. Do not push.`,
        { label: `fix #${next.number}: ${finding.title}`.slice(0, 80), phase: 'Fix', schema: FIX },
      )
      if (!fix || !fix.committed) log(`#${next.number}: no commit for the fix of "${finding.title}".`)
    }
  }
  if (findings.length > 0) {
    log(`#${next.number}: ${findings.length} findings are open after ${MAX_REVIEWS} reviews. They go in the pull request.`)
    leftForThePerson.push(...findings.map((f) => ({ ticket: next.number, ...f })))
  }

  // Backpressure. The pre-commit hook ran the gate at each commit. The loop cannot see a hook, and
  // it does not trust a report: one more agent runs the gate and changes no file.
  const gate = await agent(
    'Run `./gate.sh` in the `demo` folder. Do not change any file. ' +
      'Report if the exit code was 0 and give the last 15 lines of the output.',
    { label: `gate after #${next.number}`, phase: 'Gate', schema: GATE, effort: 'low' },
  )
  if (!gate || !gate.green) {
    log(`Stop at #${next.number}: the gate is red. A person must look.`)
    stopped = true
    break
  }
  log(`#${next.number} done: ${work.summary}`)
  open.delete(next.number)
  done.push(next.number)
}

// No pull request from a red branch: the commit of the failed ticket can be on it.
if (stopped || done.length === 0) return { done, left: [...open.keys()], leftForThePerson, pullRequest: null }

phase('Pull request')
const pr = await agent(
  'Push the current branch to `origin` and open a pull request to `main` with `gh pr create`. ' +
    `The body lists what each ticket delivered and has one line "Closes #n" for each of: ${done.join(', ')}. ` +
    (leftForThePerson.length > 0
      ? 'Add a section "Findings left for the reviewer" with these findings of the automatic review, ' +
        `which no agent fixed:\n${JSON.stringify(leftForThePerson, null, 2)}\n`
      : 'Add a section "Findings left for the reviewer" that says: none. ') +
    'Do not merge the pull request: a person reviews it.',
  { label: 'open the pull request', phase: 'Pull request', schema: PR, effort: 'low' },
)
return { done, left: [...open.keys()], leftForThePerson, pullRequest: pr && pr.url }
