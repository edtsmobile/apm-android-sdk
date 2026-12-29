# Releasing the APMKit Android SDK

Covers MOB-23 (distribution), MOB-24 (semver + compatibility) and SEC-19 (internal repository,
published checksums, locked dependency versions).

## Coordinates

```
edts.apm.android:apm-android-sdk:<version>
```

Group, artifact and version live in one place — [`gradle.properties`](gradle.properties). The POM,
`BuildConfig.LIBRARY_VERSION` and the `X-APM-Sdk` header all read from there, so a released
artifact cannot report a version different from the one it was published under.

## Versioning (MOB-24)

Semver. The rule that matters is what counts as breaking:

| Change | Bump |
|---|---|
| Removing or changing a public API signature (`APM`, `ApmConfig`, `CertificatePinningConfig`, …) | **MAJOR** |
| Changing the wire contract in a way an already-deployed backend would reject | **MAJOR** |
| Raising `minSdk` | **MAJOR** |
| Any change to the meaning of an existing field in `01` | **MAJOR** |
| New optional API, new event type, new remote-config flag | MINOR |
| Bug fix, dependency patch bump, internal refactor | PATCH |

### What "public API" means here (decided 2026-10-02, after a code review)

The supported API is **exactly what `consumer-rules.pro` keeps**: `APM`, `ApmConfig`,
`CertificatePinningConfig`, `BreadcrumbCategory` and `BreadcrumbLevel`. Only those survive R8 in an
adopting app with their names intact, so only those can be called, referenced or reflected on by name.

Everything else — `Event`, `EventQueue`, `SyncEngine`, `UserIdProvider`, `RemoteConfig`,
`FailureCategoryMapper`, and every other class in the module — is **implementation**. Since A43 (2026-10-22)
it is declared `internal`, and the module builds with Kotlin's strict explicit-API mode, so the compiler
enforces the list above: a declaration is public only if someone wrote `public` on it. It is **not** covered by
the table above, may change in any release including a PATCH, and an adopter's R8 build renames it anyway. A
change to those types is not a MAJOR bump.

Two consequences are worth being explicit about. First, when a type has to be added to the supported list
it must also be added to `consumer-rules.pro` in the same change, **and** given an explicit `public` — the build
refuses a public declaration without one, so the diff shows the promise being widened. Second, Kotlin's
`internal` is enforced by the Kotlin compiler only: in bytecode those classes are still `public`, so a Java
caller or reflection can reach them. The promise therefore stays what it was — *not supported, may change
without notice* — with the compiler now stopping Kotlin adopters from depending on them by accident.

**The wire contract is part of the public API.** An SDK talks to a backend that ships separately,
so a field the SDK renames is as breaking as a method it deletes — and worse, because it fails at
ingestion rather than at compile time. `schema_version` in the envelope (`01` §2) is the
coordination point: it moves only on a breaking wire change, and a backend rejects versions it does
not know.

### Compatibility

| SDK version | `schema_version` | minSdk | compileSdk | Notes |
|---|---|---|---|---|
| 0.1.0 | 1 | 24 | 36 | Initial internal release. Native crash symbolication unavailable — see A9b. |

Pre-1.0 means the public API may still change in MINOR releases. Say so to adopting teams
explicitly; do not let a `0.x` number imply stability it does not have.

## Publishing

Credentials are never committed (CONSTITUTION: no secrets in build files or properties).
Supply them at release time:

```bash
./gradlew :sdk:publishReleasePublicationToInternalRepository \
  -PapmMavenUrl=https://maven.internal.example.com/releases \
  -PapmMavenUsername="$APM_MAVEN_USER" \
  -PapmMavenPassword="$APM_MAVEN_PASSWORD"
```

`APM_MAVEN_URL`, `APM_MAVEN_USER` and `APM_MAVEN_PASSWORD` work as environment variables too. The
`internal` repository is registered only when a URL is supplied, so everything below still runs on
a machine with no credentials at all.

### GitHub Packages

The repository in use is `https://maven.pkg.github.com/edtsmobile/apm-android-sdk`. Nothing in
the build changes — it is an ordinary Maven repository, supplied the same way as any other:

```properties
# ~/.gradle/gradle.properties — on your machine, never in this repo
apmMavenUrl=https://maven.pkg.github.com/edtsmobile/apm-android-sdk
apmMavenUsername=<your GitHub username>
apmMavenPassword=<PAT with write:packages>
```

The token is a **classic** Personal Access Token with the `write:packages` scope
(github.com → Settings → Developer settings → Personal access tokens → Tokens (classic)).
Fine-grained tokens do not currently work with the Maven registry.

> **Consumers need a token too — even though the repository is public.** GitHub's Maven registry
> requires authentication for *reads*, unlike Maven Central. Every adopting team therefore needs a
> PAT with `read:packages` in their own `~/.gradle/gradle.properties`, and their CI needs one as a
> secret. That is real friction to weigh against an internal Nexus/Artifactory, which usually allows
> anonymous reads inside the network. It is a fine first step, not necessarily the final home.

Consumer side:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven {
            url = uri("https://maven.pkg.github.com/edtsmobile/apm-android-sdk")
            credentials {
                username = providers.gradleProperty("gpr.user").get()
                password = providers.gradleProperty("gpr.token").get()   // read:packages
            }
        }
        google(); mavenCentral()
    }
}
```

### First time: rehearse with a SNAPSHOT

A release cannot be un-released — an artifact adopters have already resolved cannot be quietly
replaced. So the first publish to a new repository should be a SNAPSHOT, which repositories treat as
overwritable:

```bash
./gradlew :sdk:publishReleasePublicationToInternalRepository \
  -PapmSdkVersion=0.1.0-SNAPSHOT \
  -PapmMavenUrl=<URL> -PapmMavenUsername=<user> -PapmMavenPassword=<token>
```

Confirm it appears in the repository, then publish `0.1.0` for real. `verifyPublication` handles
both forms — Maven rewrites SNAPSHOT filenames with a build timestamp, and the check looks up
artifacts by extension rather than by exact name for that reason.

> The `…ToInternalRepository` task only exists once `apmMavenUrl` is supplied — the repository is
> registered conditionally so the build still works on a machine with no credentials. If Gradle says
> the task does not exist, the URL did not reach it.

### Before publishing — every time

```bash
./verify.sh all              # build (sdk + verification app), unit tests, lint, size budget
./gradlew :sdk:verifyPublication
```

`verifyPublication` builds the publication into `sdk/build/local-repo` and refuses it if the AAR is
missing classes or the network-security-config resource, the sources jar is empty, the POM has a
version **range** rather than a locked version (SEC-19), or the SHA-256 manifest does not match the
bytes beside it. A release is the one operation with no undo — an artifact adopters have already
resolved cannot be quietly replaced.

Also run the device suite; several defects in this SDK were invisible to the JVM tests:

```bash
./gradlew :sdk:connectedDebugAndroidTest    # needs a device or emulator
```

### After publishing — tell the backend what the latest version is

The backoffice's "SDK version outdated" warning (`04` §3.8) compares each app's `sdk.version` with a
hand-kept map of the latest release per SDK. There is no shared source for it, so it is a step of the
release, the same as iOS's (`APMKit/VERSIONING.md`):

1. `apm-backend` — `latestSDKVersions["apm-android-sdk"]` in `internal/readapi/integration.go`.
2. `apm-ingest` — `LATEST_SDK_VERSIONS["apm-android-sdk"]` in `readapi.py` (the frozen parity oracle,
   which only takes changes like this one).

Set both to the `apmSdkVersion` in [`gradle.properties`](gradle.properties), **after** the artifact is
published. Skipping it is silent: every app on the new release is reported as outdated, or, if the map was
never set, no Android app can ever be. `apm-backend`'s `./verify.sh all` fails if the Android entry is
missing, but it cannot tell that the version is stale.

### Checksums (SEC-19)

`generateChecksums` writes `sdk/build/local-repo/CHECKSUMS-SHA256.txt`. Publish its contents with
the release notes so an adopter can verify a download by hand. Gradle additionally writes
`.md5`/`.sha1`/`.sha256`/`.sha512` beside every artifact for the repository's own integrity checks.

### Locked dependencies (SEC-19)

The POM must contain exact versions only. `verifyPublication` fails on any range. The dependency
set is deliberately small and is fixed by CONSTITUTION — adding to it requires a dated decision
there, not just a line in `libs.versions.toml`.

## Symbols (`01` §8) — a release gate

An obfuscated crash report is unreadable, and `01` §8 is blunt about the consequence: without
symbols the data is practically lost, and nobody finds out for weeks. So the upload is a gate, not
a step — `:app:uploadSymbols` **fails the build** on any non-2xx response, on a transport error, and
on a missing endpoint or token. It refuses to be a no-op, because a task that quietly does nothing
is how a release ships without symbols.

```bash
./gradlew :app:uploadSymbols \
  -PapmSymbolUploadUrl=https://symbols.internal.example.com \
  -PapmSymbolUploadToken="$APM_SYMBOL_UPLOAD_TOKEN"
```

`APM_SYMBOL_UPLOAD_URL` and `APM_SYMBOL_UPLOAD_TOKEN` work as environment variables (the same names
as APMKit's `scripts/upload-dsyms.sh`), and CI reads them from repo secrets. The token is an **upload
token**, issued per app with apm-backend's `keyctl upload-token issue` and separate from the app key
(`01` §8) — the app key is an identifier embedded in the binary (SEC-13) and must never be used to
authenticate a release.

In this repo's CI the gate needs one more setting, a repository **variable** `APM_SYMBOL_APP_ID`: the
backend app id the upload token was issued for (on a machine it comes from `apm.backendAppId` in
`local.properties`). CI also sets `APM_VERSION_CODE` to the workflow run number, which becomes the
verification app's `versionCode`: the backend keeps one `mapping.txt` per release and answers `409` to a
different one, so with a fixed build number the gate would fail from the second push that changes code.

The request is the backend's one symbol endpoint, shared with iOS (`01` §8, apm-backend feat-029):
`POST <base>/v1/apps/<app_id>/symbols?platform=android&version=<versionName>&build=<versionCode>`,
the raw `mapping.txt` as the body, the token in `X-APM-Upload-Token`, `Content-Length` set and
`Expect: 100-continue` so a refused token is answered before the body is sent. **R8 must be enabled**
(`isMinifyEnabled = true`) or there is no mapping file and the task fails. A missing app id, version or
build also fails the task: a mapping stored under a placeholder release matches no crash.

Checked end to end on 2026-11-27 against a real `cmd/symbolupload` and a database migrated with
`migrate`: the verification app's 6.4 MB mapping was stored with its `pg_map_id`, a second run answered
`already_present`, and a wrong token (`401`), a missing token, a different mapping for the same build
(`409`) and an unreachable server each failed the build.

### The adopting app uploads its own symbols

This matters and is easy to get wrong: the SDK ships as an AAR and is shrunk as part of the **host
app's** build, so the `mapping.txt` that can read a crash in the field is the host app's, not this
repo's. `gradle/scripts/symbol-upload.gradle.kts` is applied to the verification app here as the
reference implementation; an adopting team applies the same script to their own app module. Say
this explicitly in the integration document — a team that skips it gets crash reports it cannot read.

### Native symbols (A23)

`:app:uploadSymbols` also runs `:app:uploadNativeSymbols`, which uploads every unstripped `.so` from
`app/build/outputs/native-debug-symbols/release/native-debug-symbols.zip` — the file AGP writes when the
release build type sets `ndk { debugSymbolLevel = "FULL" }`. One request per file:
`POST <base>/v1/apps/<app_id>/symbols?platform=android-native`, raw body, the same upload token. No
version or build: the server reads the GNU build id from the file, which is the id a native crash carries
in `binary_images[].uuid` and the same in the stripped copy the APK ships (apm-backend feat-031).

A `.so` the server refuses as `no_symbols` (a vendor library shipped stripped) is skipped with a warning;
its frames stay library + offset. Every other failure — `401`, `409 build_id_conflict`, `400 no_build_id`,
a transport error — fails the build, and so does a release APK that ships `.so` files without a
`native-debug-symbols.zip`. An app with no native code has nothing to upload and passes.

Checked end to end on 2026-12-09 against a real `cmd/symbolupload`: the verification app's four ABIs were
stored (`uploaded`, then `already_present`), with the same build ids as the stripped APK copies; a stripped
`.so` was skipped; `409`, `401`, an unreachable server and a missing zip each failed the build.

## Known release blockers

Do not publish while either of these stands:

1. **The upload path has never run on a device.** Manual checklist item 15 is still open —
   WorkManager reported `Constraints not met` on both test emulators, so `SyncWorker` has never
   executed outside unit tests. Publishing an SDK whose upload path has never run means adopters
   find the problem.
2. **`02` §5 says a violated performance budget means no release.** All eight budget lines pass
   today; re-check with `./verify.sh budget` and the device suite before every release.
