# Contributing to EmpireCraft

EmpireCraft ships one jar per Java version, each for mods, server plugins and proxy plugins.
It connects EmpireCommunity servers to EmpireBot over EmpireLink.

## Who decides

- The owner (@Or4cu1o) decides the rules, features, EmpireLink contract and releases.
  Only the owner merges pull requests, always with a merge commit.
- The developer chooses the design, implementation and which version to support first.
- Maintainers review pull requests against the rules and contract.

The documents describe what the project needs and why. To change a
[rule](docs/rules.md), open a feature issue with its GR id, the proposed change
and the reason. Wait for the owner's decision. If the work changes the docs
or contract, get that change merged in a separate PR before the code.

## Preparing a pull request

1. Fork the repository. Branch from the latest upstream main using
   `type/short-name`, for example `fix/chat-format`.
2. Keep the PR small and about one subject. Use Conventional Commits,
   for example `fix(chat): preserve line breaks`.
3. Pin dependencies to exact releases. No snapshots. Check maintenance and
   compatibility with GPL-3.0-only. Record each new dependency's licence in
   the PR. Pin GitHub Actions to full commit SHAs.
4. Add a line under Unreleased in CHANGELOG.md in the same PR. Leave the
   version and the dated sections alone: maintainers change them in a
   [release PR](docs/project-structure.md#versions-and-releases). Tick a box
   in ROADMAP.md only in the PR that completes that item.
5. Scan staged changes with `gitleaks git --pre-commit --staged --redact`
   before each commit. Follow [AGENTS.md](AGENTS.md) for owner approvals.

AI agents are allowed and expected. Say how you used them in the PR.
Read every line you submit and be ready to explain it. You are responsible
for the whole change. Do not use AI-generated icons or gallery images.

## When a PR is ready to merge

Link the issue, cite the applicable GR ids and explain what changed and why.
List the checks you ran, the platforms and versions you started and any gaps.
Include tests for changed behaviour and a regression test for each bug fix.

Run applicable checks locally and report the results. The required CI checks
must pass. Outside contributors may need approval for workflow runs.

Maintainers must complete the review and blocking findings must be resolved.
High-risk changes also need architecture, test and security reviews of the
final commit. Keep threat models private.
