# Octave

Octave is the client for [jellyscale](https://github.com/jellyscale-org/jellyscale), being rebuilt as native apps: Android TV, Android phones, the web, and iPhone and iPad, with Android TV first to reach viewers and Apple TV later.

No app is usable yet; [Android TV](android/app-tv/README.md) has a placeholder that builds. The previous client is kept, unmaintained, at the tag `react-native-final`, and an earlier desktop app at `desktop-tauri-final`. Reusable native code, test vectors and fixtures are recoverable from `react-native-final`; new apps copy only what they reuse.

## Checks per platform

- Each platform adds its own workflow, `.github/workflows/<platform>.yml`, with its first code. It does not edit the shared `ci.yml`.
- Run it on `pull_request` and pushes to `main`, filtered by `paths` to the platform's folders, any shared folder it reads, and the workflow file itself.
- Name its jobs `<platform>-…`. Never name one `checks` or `dependency-review`: those are the required checks, run by `ci.yml` on every pull request.
- Set `permissions: contents: read`, check out with `persist-credentials: false`, and pin actions by commit, as `ci.yml` does.
- Keep its scripts in the platform's own folder and run them directly; there is no root task runner.
- Add its ecosystem to `.github/dependabot.yml` in the pull request that adds its first manifest.
- Do not add a path-filtered job to the required checks: GitHub leaves it pending, and blocks the merge, on pull requests that skip it ([GitHub's guide](https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/collaborating-on-repositories-with-code-quality-features/troubleshooting-required-status-checks)). The `ship` skill waits for every check instead.

## Read next

- [PRODUCT.md](PRODUCT.md): what Octave is
- [AGENTS.md](AGENTS.md): how the work is done
- [SECURITY.md](SECURITY.md): reporting a vulnerability

## Licence

Octave is free software under the [GNU General Public License, version 3](LICENSE).
