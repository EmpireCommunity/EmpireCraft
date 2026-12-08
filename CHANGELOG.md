# Changelog

All notable changes to this project are documented here. Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Changed

- Only community servers are served: servers that members create for themselves get no credential and there is no
  reduced mode (EmpireLink requirements and platform notes).
- First target recorded in the platform notes (NeoForge 26.3, then Paper with Geyser and Floodgate); the Java version
  follows the target instead of a fixed Java 21.
- License changed from MIT to GPL-3.0.

### Added

- Build hardening requirements as a prerequisite of the scaffold (`docs/plan.md`).
- Plan and roadmap (`docs/plan.md`): NeoForge 26.3 first, Paper next.
- Required Claude Code plugin `discord-dev` (project settings, marketplace, rules in `AGENTS.md`).
- Project documentation: README, AGENTS.md, ADR-0001 (proposed architecture and stack), EmpireLink requirements,
  platform matrix, feature map and proposed project structure.
- Project editor, line-ending and ignore settings; Claude Code project plugins.
