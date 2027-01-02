#!/usr/bin/env bash
# Refuses a tag that must not become a release. Else prints its CHANGELOG section, the text of the release.
# Usage, from the root of a checkout of the tag: check-release.sh <tag>
set -euo pipefail

die() {
  printf 'release refused: %s\n' "$1" >&2
  exit 1
}

tag=${1:?usage: check-release.sh <tag>}
version=$(sed -n 's/^version=//p' gradle.properties)
[[ $tag == "v$version" ]] || die "tag '$tag' is not 'v' + the version in gradle.properties ('$version')"
n='(0|[1-9][0-9]*)'
[[ $version =~ ^$n\.$n\.$n(-beta\.$n)?$ ]] || die "version '$version' is not SemVer 2 as x.y.z or x.y.z-beta.n"

notes=$(awk -v head="## [$version] - " '
  found && /^## / { exit }
  found { print }
  index($0, head) == 1 && substr($0, length(head) + 1) ~ /^[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]$/ { found = 1 }
  END { if (!found) exit 1 }
' CHANGELOG.md) || die "CHANGELOG.md has no section '## [$version] - YYYY-MM-DD'"
# Headings and link definitions alone say nothing.
grep -qv -e '^[[:space:]]*$' -e '^#' -e '^\[[^]]*]:' <<<"$notes" || die "the CHANGELOG.md section of $version is empty"

# First parents only: what main itself pointed at, not a commit inside a merged branch.
# The full name: a tag or branch called origin/main would win over the short one.
line=$(git rev-list --first-parent refs/remotes/origin/main) || die "cannot read origin/main"
head=$(git rev-parse HEAD)
grep -qxF "$head" <<<"$line" || die "commit $head is not in the first-parent line of origin/main"

printf '%s\n' "$notes"
