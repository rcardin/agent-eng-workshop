export const meta = {
  name: 'implement-tickets',
  description: 'Implement the open ready-for-agent tickets, one fresh agent for each ticket, then open a pull request',
  whenToUse: 'After /to-tickets, on a feature branch, when the tickets are on GitHub with the label ready-for-agent.',
  phases: [
    { title: 'Queue', detail: 'read the tickets and their blockers' },
    { title: 'Implement', detail: 'one fresh agent for each ticket' },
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
  properties: { committed: { type: 'boolean' }, summary: { type: 'string' } },
  required: ['committed', 'summary'],
}
const GATE = {
  type: 'object',
  properties: { green: { type: 'boolean' }, lastLines: { type: 'string' } },
  required: ['green', 'lastLines'],
}
const PR = { type: 'object', properties: { url: { type: 'string' } }, required: ['url'] }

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
// from the first ticket that has no commit.
const open = new Map(queue.tickets.filter((t) => !t.committed).map((t) => [t.number, t]))
const done = queue.tickets.filter((t) => t.committed).map((t) => t.number)
const before = done.length
let stopped = false
const MAX_TICKETS = 6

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
      'Read the file `.claude/skills/implement/SKILL.md` and follow it. ' +
      'The seams for the tests are agreed: the use case ports in `application.port.in` and the CLI. ' +
      'Read the parent spec issue if the ticket names one. Do only this ticket. ' +
      `Put "Refs #${next.number}" in each commit message. Do not push and do not close the issue.`,
    { label: `implement #${next.number}`, phase: 'Implement', schema: WORK },
  )

  // Backpressure: a second agent runs the gate. The loop does not trust the report of the first one.
  const gate = await agent(
    'Run `./gate.sh` in the `demo` folder. Do not change any file. ' +
      'Report if the exit code was 0 and give the last 15 lines of the output.',
    { label: `gate after #${next.number}`, phase: 'Gate', schema: GATE, effort: 'low' },
  )

  if (!work || !work.committed || !gate || !gate.green) {
    log(`Stop at #${next.number}: the gate is red or nothing was committed. A person must look.`)
    stopped = true
    break
  }
  log(`#${next.number} done: ${work.summary}`)
  open.delete(next.number)
  done.push(next.number)
}

// No pull request from a red branch: the commit of the failed ticket can be on it.
if (stopped || done.length === 0) return { done, left: [...open.keys()], pullRequest: null }

phase('Pull request')
const pr = await agent(
  'Push the current branch to `origin` and open a pull request to `main` with `gh pr create`. ' +
    `The body lists what each ticket delivered and has one line "Closes #n" for each of: ${done.join(', ')}. ` +
    'Do not merge the pull request: a person reviews it.',
  { label: 'open the pull request', phase: 'Pull request', schema: PR, effort: 'low' },
)
return { done, left: [...open.keys()], pullRequest: pr && pr.url }
