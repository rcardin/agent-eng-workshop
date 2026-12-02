#!/usr/bin/env bash
# The quality gate. One command, one answer: exit 0 means "you may commit".
# Order: format, tests + architecture rules, lint, CRAP, mutation testing.
# Quiet on success, short and specific on failure: the reader is an agent with a limited context.
set -uo pipefail
cd "$(dirname "$0")"
mkdir -p target
log=target/gate.log

if mvn -B -Pgate verify "$@" >"$log" 2>&1; then
  grep -h '^CRAP: OK' "$log"
  grep -h '^>> Generated .* mutations' "$log"
  echo "GATE: OK"
  exit 0
fi

echo "GATE: FAILED"
grep -E '^\[ERROR\] +(Tests run|.*(Test|Rule)[.:]|Architecture Violation|Rule |.*was violated|.*PMD Failure|Failed to execute goal)|^CRAP|^  .*: CRAP|^Fix:|Run .mvn spotless:apply.|Mutation score of' "$log" \
  | sed 's/^\[ERROR\] *//' | awk '!seen[$0]++' | head -40
if grep -q 'Mutation score of' "$log" && [ -f target/pit-reports/mutations.xml ]; then
  java scripts/Survivors.java target/pit-reports/mutations.xml
fi
echo "Full log: demo/$log"
exit 1
