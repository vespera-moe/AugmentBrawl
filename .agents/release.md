# Release process

[Workflow](README.md) · **English** · [한국어](ko/release.md) · [Operator guide](../docs/release.md)

## Decide what is authorized

Review the [release workflow](../.github/workflows/release.yml) at the intended tag. Branch pushes, tag pushes and pull requests run build checks. Saving a draft or editing release notes does not run this workflow. Publishing a prerelease runs the build. **Publishing a stable release in the upstream repository can restart the live game automatically.** A changed build disconnects players and ends the match. Confirm the impact, migration risks, pack changes and timing with the user before publishing. If the user requires an empty server, verify the player count immediately before publication. A local build request ends with local files.

## Prepare a candidate

1. Check the intended repository, branch, reviewed commit, contributing authors and outstanding changes. For a changed JAR, choose a new numeric `X.Y.Z` before release. Update [build.gradle](../build.gradle) and [plugin.yml](../src/main/resources/plugin.yml) together. Use that same number as the tag and release title.
2. Update the English and Korean patch histories and run `./gradlew writeReference`. Run the [full checks](README.md) on a clean build, including [the artifact check](../deploy/check_build.py). Verify the embedded `brawl-icons.zip` matches the standalone pack byte for byte. Record the JAR SHA-256 and the pack SHA-1.
3. For an authorized publication, sign the reviewed commit and tag locally and verify them. Use English Conventional Commits and preserve contributor attribution. Sign the exact candidate JAR with a detached ASCII-armored signature. Verify the signature against the JAR. Keep private signing material local.
4. Lead the notes with what a player will notice, give a concrete example using augment names, describe upgrade actions and link the matching Korean notes. Include the two hashes. Review links, version and attachment names before publishing.

| Release file | Producer and check |
| --- | --- |
| `AugmentBrawl-X.Y.Z.jar` | Actions publishes the tested JAR after attestation. Verify it against the local candidate. |
| `AugmentBrawl-X.Y.Z.jar.asc` | Attach the detached signature to the draft. Check it against the downloaded release JAR. |
| `AugmentBrawl-Icons-X.Y.Z.zip` | Attach the pack from `build/distributions` to the draft. Compare it with the embedded pack. |

[GitHub provides tag source downloads](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases). Keep custom source ZIPs out of the build, CI validation, uploads and release file list. Leave past assets intact.

## Follow an approved release to completion

- Watch `build → attest → publish → deploy`. Check repository, workflow, tag, commit and checksum. The deploy job verifies the public JAR before passing it to the [receiver](../deploy/receiver.py). Do not replace a conflicting asset or bypass verification.
- Verify server readiness, loaded plugin version, settings and pack download against the recorded hash. Identical installed artifacts may pass without a restart. Report the observed result separately from publication.
- On failure, check the failed stage and recovery status. The receiver backs up the plugin and settings and attempts restoration on an installation failure. Confirm the previous service and pack before retrying. A backup of plugin settings does not include the whole world. A code rollback needs a new version. Review and confirm any separate changes to the installed receiver, secrets or running server.
