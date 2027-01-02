#!/usr/bin/env bash
# check-release.sh in throwaway repositories: a good beta, a good 1.0.0 and each refusal once.
set -euo pipefail

script=$(cd "$(dirname "$0")" && pwd)/check-release.sh
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
export GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_NOSYSTEM=1
export GIT_AUTHOR_NAME=test GIT_AUTHOR_EMAIL=test@example.invalid
export GIT_COMMITTER_NAME=test GIT_COMMITTER_EMAIL=test@example.invalid

# A repository at <version> with <changelog>, its only commit on origin/main.
repo() {
  cd "$(mktemp -d "$tmp/XXXXXX")"
  git init -q
  printf 'version=%s\n' "$1" >gradle.properties
  printf '%b' "$2" >CHANGELOG.md
  git add .
  git commit -qm release
  git update-ref refs/remotes/origin/main HEAD
}

fail() {
  printf 'FAIL: %s\n' "$1" >&2
  exit 1
}

passes() {
  local out
  out=$(bash "$script" "$1") || fail "$1 was refused"
  [[ $out == "$2" ]] || fail "$1 has other notes: $out"
  echo "passed: $1"
}

refuses() {
  local out
  if out=$(bash "$script" "$1" 2>&1); then fail "$1 passed, expected: $2"; fi
  [[ $out == *"release refused: "*"$2"* ]] || fail "$1: expected '$2', got: $out"
  echo "$out"
}

repo 1.0.0-beta.1 '## [Unreleased]\n\n## [1.0.0-beta.1] - 2027-01-02\n\n- First.\n\n## [0.1.0] - 2026-01-01\n\n- Old.\n'
passes v1.0.0-beta.1 $'\n- First.'

final='## [1.0.0] - 2027-02-03\n\n### Added\n\n- Final.\n'
repo 1.0.0 "$final"
passes v1.0.0 $'\n### Added\n\n- Final.'
refuses v1.0.1 "is not 'v' + the version"

repo 1.0.0+7 "$final"
refuses v1.0.0+7 'is not SemVer 2'

repo 1.0.1 "$final"
refuses v1.0.1 'has no section'

repo 1.0.0 '## [1.0.0] - 2027-02-03\n\n### Added\n\n## [0.1.0] - 2026-01-01\n\n- Old.\n'
refuses v1.0.0 'is empty'

repo 1.0.0 "$final"
git commit -qm unreviewed --allow-empty
refuses v1.0.0 'is not in the first-parent line'

repo 1.0.0 "$final"
git checkout -qb branch
git commit -qm middle --allow-empty
git commit -qm tip --allow-empty
git checkout -q -
git merge -q --no-ff -m merge branch
git update-ref refs/remotes/origin/main HEAD
passes v1.0.0 $'\n### Added\n\n- Final.'
git checkout -q branch~1
refuses v1.0.0 'is not in the first-parent line'
