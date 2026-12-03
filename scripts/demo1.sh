#!/usr/bin/env bash
# Demo 1, "the same task, four times": start one agent session from one starting state.
#
#   scripts/demo1.sh 1    prompt only            (branch run-1-prompt)
#   scripts/demo1.sh 2    context                (branch run-2-context)
#   scripts/demo1.sh x    sensors, no guides     (branch run-x-sensors-only)
#   scripts/demo1.sh 3    guides and sensors     (branch run-3-harness)
#
# Each call makes a new Git worktree OUTSIDE the repository, so the agent sees only the demo
# project. The session is isolated from your personal Claude Code configuration: no user
# CLAUDE.md, plugins, skills, hooks or MCP servers. Only what is in the repository counts.
#
# HEADLESS=1 scripts/demo1.sh 2   runs without the interactive screen and writes a log.
set -euo pipefail

case "${1:-}" in
  1) branch=run-1-prompt ;;
  2) branch=run-2-context ;;
  x) branch=run-x-sensors-only ;;
  3) branch=run-3-harness ;;
  *) sed -n '2,12p' "$0"; exit 2 ;;
esac

repo=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
runs=${DEMO_RUNS_DIR:-"$repo/../$(basename "$repo")-runs"}
name="live-$1-$(date +%H%M%S)"
mkdir -p "$runs"
git -C "$repo" worktree add -q -b "$name" "$runs/$name" "$branch"
git -C "$repo" config core.hooksPath .githooks
cd "$runs/$name/demo"
echo "Worktree: $runs/$name (branch $name, from $branch)"

task=$(cat "$repo/scripts/demo1-task.txt")
isolation=(
  --model "${DEMO_MODEL:-claude-opus-5-5}"
  --setting-sources project,local
  --strict-mcp-config
  --settings "{\"claudeMdExcludes\":[\"$HOME/.claude/**\"]}"
  --permission-mode acceptEdits
  --allowedTools "Bash,Read,Edit,Write"
)
export CLAUDE_CODE_DISABLE_AUTO_MEMORY=1

if [ "${HEADLESS:-0}" = 1 ]; then
  claude -p "$task" "${isolation[@]}" --max-turns 80 \
    --output-format stream-json --verbose --include-hook-events \
    </dev/null >"$runs/$name.jsonl" 2>"$runs/$name.err"
  echo "Log: $runs/$name.jsonl"
else
  claude "$task" "${isolation[@]}"
fi
echo "Judge the result with: scripts/judge.sh $runs/$name"
