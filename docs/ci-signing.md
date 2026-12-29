# CI signing isolation

Validation on main/develop pushes and PRs builds both distributions, runs app,
termlib, and SSH JVM tests, runs app/termlib lint, compiles instrumentation, and
checks native packaging. PR emulator tests run in a disposable CI device.
Validation never consumes the release signing secrets.

Only a develop push or a protected main push can enter `sign-test-package`.
Develop does not require branch protection. The job depends on successful
validation; PRs and manual runs cannot enter it. It downloads the unsigned
artifacts from that same workflow run, with digest mismatch treated
as failure. A fresh runner invokes SDK zipalign/apksigner directly. It neither
checks out the repository nor invokes its Gradle or scripts. Permissions are
contents:read. The temporary keystore is deleted by an EXIT trap.

Repository administration must configure the `ci-signing` environment with
branch deployment policies restricted to the named main/develop branches and
the existing
ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, and
ANDROID_KEY_PASSWORD environment secrets. Any missing signing secret fails the
signing job and reports only the missing configuration name.

The publishing workflow reads the same four secrets from a separate
`production-release` environment, restricted to `main`. Keep the secrets out of
the repository level, where every workflow could read them. The keystore is
PKCS12, so ANDROID_KEY_PASSWORD must equal ANDROID_KEYSTORE_PASSWORD.

## Signing identity of this fork

Releases of `elraro/MangoSSH` are signed with the fork's own certificate:

```text
SHA-256 3b176e0b4549c52718c7cc6e01930a6762b45fa4aeb3f258c29f10721a6a3864
```

Compare it with `apksigner verify --print-certs`. Android does not install these
builds over an upstream or F-Droid copy, and the in-app updater checks this
repository's releases because it only accepts the installed certificate. GitHub
cannot return a stored secret, so the key owner must keep an offline copy of the
keystore and its password. Without them, installed copies can never be updated.

Successful signing uploads `MangoSSH-release-test-<full commit SHA>` for 14 days.
It contains both release APKs signed with the developer key:
`MangoSSH-ci-<12-character commit SHA>.apk` and
`MangoSSH-ci-<12-character commit SHA>-fdroid.apk`. Both APKs must pass signature
and 16 KiB alignment checks before upload. Concurrent pushes retain the existing
cancel-in-progress behavior, prioritizing delivery of the latest commit.

Do not install the signed test artifact over an Android Studio debug application.
Developer emulator validation uses the same debug certificate and data-preserving
replacement installation, followed by explicit `am instrument` on audited tests.
