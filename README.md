# android-library-template

A pure-Kotlin Android library template. No native code, no generated
code, no Compose in the library, no Hilt/KSP/Room/Retrofit — the
library has zero runtime dependencies (kotlin-stdlib only) and ships
as an AAR.

This is the library counterpart to
[android-jetpack-compose-template](https://github.com/auricvex/android-jetpack-compose-template)
(for apps) and
[rust-library-template](https://github.com/auricvex/rust-library-template)
(for pure Rust libraries). The example API mirrors the Rust template's
`greet()` so the two feel familiar: `greet(name)` builds a `Greeting`,
and `Greeter` is the stateful version of the same API. The sibling
[android-uniffi-template](https://github.com/auricvex/android-uniffi-template)
is the same shape with a Rust core behind it; this template is the
pure-Kotlin one.

## Layout

| Path | Role |
| --- | --- |
| `library/` | Android library module: the AAR, the public Kotlin API, JVM unit tests |
| `sample/` | Compose sample app consuming `:library` (and its instrumented test) |
| `build-logic/` | Convention plugins (AGP markers and the Compose BOM are pinned here, not in the version catalog) |
| `gradle/libs.versions.toml` | Version catalog for everything else |
| `scripts/` | `rename.sh`, `check-prereqs.sh`, `check-version-pins.sh` |
| `.github/workflows/` | `ci.yml` (Lint / Test / Build), weekly `audit.yml`, tag-driven `release.yml` + Dependabot weekly |

## Requirements

- JDK 17, Android SDK with platform 37.2 and build-tools 37.0.0, `just`

`just` lives in `~/.cargo/bin`, which non-interactive shells do not put
on `PATH` -- if `just` is not found, run `export PATH="$HOME/.cargo/bin:$PATH"` first.

Run `./scripts/check-prereqs.sh` to verify the host, or `just setup`.

## Getting started

```sh
git clone https://github.com/auricvex/android-library-template.git my-lib
cd my-lib
scripts/rename.sh my-lib com.example.mylib
just setup
just ci
```

Then run the sample on an emulator:

```sh
./gradlew :sample:installDebug
```

## Usage

Kotlin (`dev.auricvex.library`, in `library/`):

```kotlin
import dev.auricvex.library.greet
import dev.auricvex.library.Greeter
import dev.auricvex.library.Formality

val greeting = greet("Ade")              // Greeting(name, message)
val greeter = Greeter(Formality.Formal)
greeter.greet("Ade")                     // "Good day, Ade."
greeter.greetingsServed                  // 1
```

Errors are typed: `greet()` throws `GreetError.EmptyName` when the
name is empty (after trimming) and `GreetError.NameTooLong` when it
is longer than 100 characters.

## Renaming

```sh
scripts/rename.sh <new-kebab-name> <new-package-id>
```

This renames the Kotlin package, the Gradle coordinates (groupId and
artifactId), and the template name together. Run it once, before you
add your own code, then run `just ci`.

## Development

- `just ci` — the gate: lint, detekt, ktlint, binary-compatibility
  check (`apiCheck`), assemble, JVM unit tests.
- `./gradlew :library:publishToMavenLocal` — publish the AAR to the
  local Maven repo (AAR + sources + Javadoc jars + POM + `.module`).

### Explicit API mode

The library module runs `explicitApi()` in strict mode (see the
library convention plugin): every public declaration needs an
explicit visibility modifier and return type. That is the first
binary-compatibility gate. The second is the binary compatibility
validator (BCV) 0.18.2, wired in v1: on AGP 9 BCV never registers
its tasks unless `kotlin-android` is applied, which AGP 9 forbids
(BCV#312, still open), so the library convention plugin registers
hand-rolled `apiBuild` / `apiCheck` / `apiDump` tasks driving BCV's
own task types from the release compile tasks. `apiCheck` runs
inside `just ci` and fails the build on any public ABI change not
reflected in the committed `library/api/library.api`. The workflow:

```sh
./gradlew :library:apiDump    # after an intentional API change: rewrite library/api/library.api
./gradlew :library:apiCheck   # verify the ABI matches the committed dump
```

Never run `apiDump` and `apiCheck` in one Gradle invocation:
`apiCheck` reads the committed file with no declared dependency on
`apiDump`, so the two are unordered in a single invocation. If a
future BCV/KGP release fixes #312, the hand-rolled `apiCheck`
registration will collide with upstream's own task — that build
failure is the signal to delete the hand-rolled block.

### Publishing

v1 publishes to Maven Local (`./gradlew :library:publishToMavenLocal`)
for external consumers; the `sample/` module consumes the library
directly via `project(":library")`. Publishing is the vanniktech
gradle-maven-publish plugin 0.37.0 with Dokka 2.3.0 (markers pinned
in `build-logic`, `mavenPublishing` coordinates + POM in
`library/build.gradle.kts`): one `publishToMavenLocal` lands the AAR
+ sources jar + Javadoc jar (real Dokka HTML) + POM + `.module`
under `io/github/auricvex/android-library-template/0.1.0/`.
Releasing to Maven Central is wired up: `publishToMavenCentral()`
with a manual release (the deployment waits in the Central Portal
for a hand publish), driven by the tag-triggered `release.yml`.
Claiming the namespace, the GPG key, and the repository secrets are
one-time setup — see `RELEASING.md`.
If vanniktech ever fights a future AGP, the hand-rolled fallback is
the `maven-publish` + `singleVariant("release")` + `afterEvaluate`
publication pattern from android-uniffi-template.

### Version pins

- Kotlin `2.5.0`, AGP `9.5.3`, Gradle `9.9.4`, JDK 17,
  vanniktech maven-publish `0.37.0`, Dokka `2.3.0`, BCV `0.18.2`.
- The AGP markers, the vanniktech/Dokka markers and the Compose BOM
  (`2026.12.00`) are pinned in `build-logic`, not in the version
  catalog: a Dependabot PR that touches only `libs.versions.toml`
  does not change the effective version of those. The catalog mirrors
  the vanniktech / Dokka / BCV versions for Dependabot surface only.
- AGP 9 has Kotlin built in: never apply `org.jetbrains.kotlin.android`.

## CI

Three workflows:

- `ci.yml` — one consolidated workflow on `push` / `pull_request` to
  `main`, three jobs: Lint (version-pin guard, lint, detekt, ktlint,
  `apiCheck`), Test (JVM unit tests), Build (AAR + sample APK, AAR
  artifact). Docs-only changes are skipped via `paths-ignore`; the
  shared Gradle cache is written only by `main`, PRs restore it
  read-only.
- `audit.yml` — weekly (plus manual dispatch) OSV-Scanner run over
  the Gradle dependency graph: lockfiles are generated in-job and
  the library, sample, and build-logic graphs are scanned. A known
  vulnerability fails the job.
- `release.yml` — on a `v*` tag: verifies the tag matches the
  `coordinates()` version and a `CHANGELOG.md` section exists, runs
  the check gate, uploads a signed deployment to Maven Central
  (manual publish in the Central Portal), and creates the GitHub
  Release with the AAR attached. Dispatch it with `dry_run=true` to
  verify the publication without uploading. See `RELEASING.md`.

Dependabot runs weekly for gradle and GitHub Actions.

Instrumented tests (`:sample:connectedDebugAndroidTest`) run locally on
the dev VM emulator only, not in CI: GitHub Linux runners have no
hardware acceleration, so the emulator never boots there.

## License

Dual MIT OR Apache-2.0 — see `LICENSE-MIT` and `LICENSE-APACHE`.
