# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html)
for the Kotlin API surface.

## [Unreleased]

### Added

- Weekly `audit.yml`: OSV-Scanner over the Gradle dependency graph
  (lockfiles generated in-job; library, sample, and build-logic
  scanned), failing on known vulnerabilities.
- Tag-driven `release.yml` + `RELEASING.md`: signed Maven Central
  deployment with a manual publish in the Central Portal, GitHub
  Release with the changelog section as notes and the AAR attached,
  and a dry-run dispatch that needs no secrets.

### Changed

- Publishing now declares `publishToMavenCentral()` (manual release);
  signing still only applies when a key is present, so local
  `publishToMavenLocal` stays unsigned.

### Fixed

- Pinned jackson to 2.22.3 in build tooling (Dokka's runtime resolved
  the vulnerable 2.22.2; found by the new audit).

### Changed

- CI consolidated into one `ci.yml` (Lint / Test / Build jobs) with a
  shared Gradle cache written only by `main`, docs-only
  `paths-ignore`, and job timeouts, matching the other templates.
- Gradle wrapper 9.9.3 → 9.9.4 (lint flags the older wrapper as an
  error once a newer Gradle ships).

## [0.1.0] - 2026-12-10

### Added

- Initial template (not yet published): pure-Kotlin Android library (`greet`, `Greeting`,
  `Formality`, `GreetError`, `Greeter`) with strict `explicitApi()`,
  zero runtime dependencies, `consumer-rules.pro`, JVM unit tests
  (JUnit 5), Compose sample app with an instrumented test, rename
  script, and per-stage CI.
- Publishing via vanniktech gradle-maven-publish 0.37.0 + Dokka
  2.3.0 (replaces the hand-rolled `maven-publish` /
  `singleVariant` / `afterEvaluate` publication): `publishToMavenLocal`
  lands the AAR + sources jar + Javadoc jar (real Dokka HTML) + POM
  + `.module`, with POM name / description / license (Apache-2.0 +
  MIT) / developer / SCM.
- Binary-compatibility gate: BCV 0.18.2 with hand-rolled `apiBuild` /
  `apiCheck` / `apiDump` (BCV's own registration never fires under
  AGP 9, BCV#312); `apiCheck` runs in `just ci` and in CI, and the
  committed `library/api/library.api` dump is the ABI contract.
