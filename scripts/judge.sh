#!/usr/bin/env bash
# Judge a demo result with the sensors of run 3, one sensor at a time.
#
#   scripts/judge.sh <worktree of a run>
#
# The gate stops at the first failure. The judge does not: it reports every sensor, so you can
# show what each one sees. It copies the harness of run 3 into the worktree and applies the
# code format, so use it only on a demo worktree.
set -uo pipefail

work=${1:?usage: scripts/judge.sh <worktree>}
cd "$work" || exit 2
git checkout -q run-3-harness -- demo/pom.xml demo/gate.sh demo/scripts demo/config \
  demo/src/test/java/dev/workshop/library/ArchitectureTest.java demo/src/test/resources
cd demo && mkdir -p target
log=target/judge
mvnq() { mvn -B -Pgate "$@"; }
verdict() { if [ "$2" = 0 ]; then echo "[ OK ] $1"; else echo "[FAIL] $1"; fi; }

mvnq -q spotless:check >"$log-format.log" 2>&1
verdict "Format (Spotless)" $?
mvnq -q spotless:apply >/dev/null 2>&1

mvnq -Dmaven.test.failure.ignore=true test jacoco:report >"$log-test.log" 2>&1
! grep -q -E 'Tests run:.*(Failures: [1-9]|Errors: [1-9])|COMPILATION ERROR|BUILD FAILURE' "$log-test.log"
verdict "Tests and architecture rules (JUnit, ArchUnit)" $?
grep -E "Rule '.*was violated|^(Method|Field|Constructor|Class) <.*\.java:[0-9]+\)" "$log-test.log" \
  | sed -E "s/^.*Rule '/  Rule: /; s/' was violated.*$//; s/, because .*Fix: /@      Fix: /" \
  | sed -E "s/^(Method|Field|Constructor|Class) </    \1 </; s/dev\.workshop\.library\.//g" \
  | tr '@' '\n' | awk '!seen[$0]++'

mvnq -q -DskipTests pmd:check >"$log-pmd.log" 2>&1
verdict "Lint (PMD)" $?
grep -E 'PMD Failure' "$log-pmd.log" | sed 's/^\[[A-Z]*\] */    /'

if [ -f target/site/jacoco/jacoco.xml ]; then
  java scripts/Crap.java target/site/jacoco/jacoco.xml 8 >"$log-crap.log" 2>&1
  verdict "CRAP, threshold 8" $?
  grep -E '^CRAP: OK|^  .*: CRAP' "$log-crap.log" | sed 's/^  */    /; s/^CRAP: OK\. */    /'
else
  verdict "CRAP, threshold 8 (no coverage report: the build is broken)" 1
fi

mvnq test-compile org.pitest:pitest-maven:mutationCoverage >"$log-pit.log" 2>&1
verdict "Mutation testing (PIT), threshold 100%" $?
grep -h '^>> Generated .* mutations' "$log-pit.log" | sed 's/^>> */    /'
if [ -f target/pit-reports/mutations.xml ]; then
  java scripts/Survivors.java target/pit-reports/mutations.xml 2>&1 | grep -E 'SURVIVED|NO_COVERAGE' | sed 's/^  */    /'
fi

echo
echo "No sensor knows the domain. One check by hand, from docs/domain.md:"
if grep -rqi 'sunday' src/main; then
  echo "    The code mentions Sunday: read it, then try the case due Friday, back Monday = 1.00 EUR"
else
  echo "    The code never mentions Sunday: due Friday, back Monday costs 1.50 EUR and must cost 1.00 EUR"
fi
echo "Logs: $work/demo/$log-*.log"
