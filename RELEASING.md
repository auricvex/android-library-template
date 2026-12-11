# Releasing

Releases publish the library to Maven Central via the vanniktech
gradle-maven-publish plugin, driven by `.github/workflows/release.yml`.
The upload uses a **manual** release: the deployment lands in the
Central Portal and nothing goes live until you publish it there by
hand. That last click is deliberate — a bad tag can be dropped in the
Portal instead of becoming an immutable Central artifact.

## One-time setup

### 1. Claim a Maven Central namespace

The `groupId` in the `coordinates(...)` call in
`library/build.gradle.kts` must be a namespace you own on the
[Central Portal](https://central.sonatype.com/):

- **`io.github.<username>`** — verified by creating a public
  repository with the name the Portal gives you under that GitHub
  account. No domain needed. This is what the template ships with
  (renamed by `scripts/rename.sh`).
- **Your own domain** (e.g. `dev.example`) — verified with a DNS TXT
  record on the domain.

Register on the Portal, add the namespace, and complete its
verification before the first release. The `artifactId` is yours to
choose; it only has to be unique within the namespace.

### 2. Create a Central Portal user token

In the Portal: account menu → **View Account** → **Generate User
Token**. The token username/password pair is what CI authenticates
with — never your Portal login password.

### 3. Create a GPG signing key and publish the public key

Central requires every artifact to carry a GPG signature it can
verify against a public keyserver:

```sh
gpg --quick-generate-key "Your Name <you@example.com>" rsa4096 sign 2y
gpg --list-secret-keys --keyid-format=short   # note the 8-hex key id
gpg --keyserver keyserver.ubuntu.com --send-keys <full-fingerprint>
gpg --armor --export-secret-keys <full-fingerprint>   # for the secret below
```

Publish the public key to a keyserver Central checks (for example
`keyserver.ubuntu.com`) and give it a few minutes to propagate before
the first release. Keep an offline backup of the private key and its
passphrase: losing them means future releases need a new key.

### 4. Add the repository secrets

Settings → Secrets and variables → Actions:

| Secret | Value |
| --- | --- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal user token username |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal user token password |
| `MAVEN_CENTRAL_SIGNING_KEY` | ASCII-armored GPG private key (full block) |
| `MAVEN_CENTRAL_SIGNING_KEY_ID` | GPG key id, short 8-hex form |
| `MAVEN_CENTRAL_SIGNING_PASSWORD` | GPG key passphrase |

No credential ever goes in a file in the repo.

## Cutting a release

1. Bump the version in `coordinates(...)` in
   `library/build.gradle.kts`.
2. Move the `CHANGELOG.md` Unreleased entries into a new
   `## [<version>] - <date>` section. The section is required — the
   workflow fails without it — and becomes the GitHub Release notes.
3. Commit, then tag and push:

   ```sh
   git tag v<version>
   git push origin main v<version>
   ```

4. The Release workflow verifies the tag matches `coordinates()`,
   runs the full check gate, publishes signed to Maven Local and
   verifies the artifacts and signatures, uploads the deployment to
   Maven Central, and creates the GitHub Release with the AAR
   attached.
5. In the [Central Portal](https://central.sonatype.com/), open
   **Deployments**, check the validated deployment, and click
   **Publish**. Until then nothing is public; **Drop** discards it.

Published versions are immutable on Central: a mistake means a new
patch version, never a re-upload.

## Dry run

Actions → Release → Run workflow, with the version and
`dry_run=true`. It runs everything except the Central upload and the
GitHub Release. With the signing secrets present it verifies real
signatures; without them it publishes unsigned to Maven Local and
warns. Use it after changing the publishing setup, and before the
first real tag.
