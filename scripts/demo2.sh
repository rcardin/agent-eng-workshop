#!/usr/bin/env bash
# Demo 2, "from a need to a pull request": start an interactive session for the grilling.
#
#   scripts/demo2.sh
#
# It makes a new Git worktree OUTSIDE the repository, on a new feature branch from demo-2-start,
# and starts Claude Code with the first step of the workflow. The session is isolated from your
# personal configuration: only the skills and rules in the repository count.
#
# In the session, in order:
#   1. answer the questions of /grill-me until the agent says that the frontier is empty
#   2. /to-spec       (confirm the test seams; it publishes the spec as a GitHub issue)
#   3. /to-tickets    (approve the breakdown; it publishes the tickets)
#   4. Run the workflow implement-tickets
#      (for each ticket: one fresh agent implements it, three reviewers and a skeptic review it,
#      one fixer for each finding, one agent runs the gate. Then a pull request)
#   5. review the pull request yourself. The workflow does not merge it.
#
# The workflow keeps its state in Git: if it stops, start it again and it goes on from the first
# ticket that has no "Refs #n" commit.
set -euo pipefail

repo=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
runs=${DEMO_RUNS_DIR:-"$repo/../$(basename "$repo")-runs"}
name="reservations-$(date +%H%M%S)"
mkdir -p "$runs"
git -C "$repo" worktree add -q -b "$name" "$runs/$name" demo-2-start
git -C "$repo" config core.hooksPath .githooks
cd "$runs/$name/demo"
echo "Worktree: $runs/$name (branch $name, from demo-2-start)"

need=${1:-"A member wants to reserve a book that is on loan, to get it when it comes back."}
export CLAUDE_CODE_DISABLE_AUTO_MEMORY=1
claude "/grill-me $need" \
  --model "${DEMO_MODEL:-claude-opus-5-5}" \
  --setting-sources project,local \
  --strict-mcp-config \
  --settings "{\"claudeMdExcludes\":[\"$HOME/.claude/**\"]}" \
  --permission-mode acceptEdits \
  --allowedTools "Bash,Read,Edit,Write,Glob,Grep,Agent,Skill,Workflow"
