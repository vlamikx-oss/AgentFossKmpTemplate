#!/bin/sh
# SPDX-FileCopyrightText: The AgentFoss contributors
# SPDX-License-Identifier: MIT
#
# The Developer Certificate of Origin check (ADR-0002): every commit in the range carries a `Signed-off-by:` line with
# its author's address, which `git commit -s` adds. Merge commits are skipped. It fails with one [AF-CI-03] line per
# commit that lacks it.
#
#   scripts/ci/check-dco.sh [<base> [<head>]]
#
# The commits in base..head are checked; head defaults to HEAD. DCO_BASE and DCO_HEAD stand in for the arguments, as
# the workflow passes them. With no base, or the all-zero one GitHub sends for a new branch, only head is checked.
# Before opening a pull request: scripts/ci/check-dco.sh origin/main
set -eu

base=${1:-${DCO_BASE:-}}
head=${2:-${DCO_HEAD:-}}
head=${head:-HEAD}

case "$base" in
    '' | *[!0]*) ;;
    *) base= ;; # 000…0: the branch is new, so nothing before it is known.
esac
if [ -n "$base" ] && ! git rev-parse -q --verify "$base^{commit}" >/dev/null; then
    # A force-push leaves the old base behind, so the range is unknown.
    echo "check-dco.sh: the base $base isn't in this clone, so only $head is checked." >&2
    base=
fi
if [ -n "$base" ]; then
    range="$base..$head"
    fix="sign the commits off with git rebase --signoff $base, then force-push the branch"
else
    range="-1 $head"
    fix="sign the commit off with git commit --amend --signoff --no-edit, then force-push the branch"
fi

# shellcheck disable=SC2086 # $range is one or two arguments on purpose.
commits=$(git rev-list --no-merges $range)
status=0
count=0
for commit in $commits; do
    count=$((count + 1))
    email=$(git log -1 --format=%ae "$commit")
    if git log -1 --format='%(trailers:key=Signed-off-by,valueonly)' "$commit" | grep -qiF "<$email>"; then
        continue
    fi
    short=$(git rev-parse --short "$commit")
    subject=$(git log -1 --format=%s "$commit")
    echo "[AF-CI-03] commit $short \"$subject\" has no Signed-off-by: line for its author <$email>, at commit" \
        "$short. Fix: $fix. Why: docs/adr/0002-dco-and-ai-disclosure.md"
    status=1
done
[ "$status" -eq 0 ] && echo "check-dco.sh: $count commits signed off (${range#-1 })."
exit "$status"
