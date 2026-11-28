#!/bin/sh
# SPDX-FileCopyrightText: The AgentFoss contributors
# SPDX-License-Identifier: MIT
#
# Validates renovate.json5 with Renovate's own validator, in strict mode, so a broken config fails the pull request
# instead of silently stopping the dependency updates (ADR-0029). Needs Node.js with npx, which GitHub's runners have.
#
#   scripts/ci/check-renovate.sh
set -eu

# renovate: datasource=npm depName=renovate
renovate_version=45.3.2

repo=$(cd "$(dirname "$0")/../.." && pwd)
cd "$repo"
if ! command -v npx >/dev/null 2>&1; then
    echo "check-renovate.sh: npx isn't on the PATH; install Node.js (https://nodejs.org)." >&2
    exit 1
fi
npx --yes --package "renovate@$renovate_version" -- renovate-config-validator --strict renovate.json5
