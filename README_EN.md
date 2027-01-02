<div align="center">
  <img src="docs/icon.png" alt="App Icon" width="100" />
  <h1>RikkaHub Plus</h1>

A native Android LLM chat client that supports switching between different providers for conversations 🤖💬

简体中文 | English

</div>

<div align="center">
  <img src="docs/img/poster.png" alt="RikkaHub Plus" width="800" />
</div>

> [!NOTE]
> This is a personal fork of [RikkaHub](https://github.com/rikkahub/rikkahub). Upstream does not accept
> third-party changes, so it lives on its own. Everything except the changes listed below is upstream `master`.

## 🚀 Download

🔗 [Download the APK from Releases](../../releases/latest)

Built by GitHub Actions on every push to `master`. Updates install over the previous build, and the package
is separate from the official RikkaHub so both can be installed at once.

## Features

Base features are the same as upstream [RikkaHub](https://github.com/rikkahub/rikkahub). Changes and additions in this fork:

- **Phone Use**
  - Android 8.0 – 10 support: uses user-authorized screen capture instead of the accessibility screenshot API (Settings → Assistant → Local tools → Phone Use → Screen capture; only shown below Android 11, stops when toggled off or when the app restarts).
  - Shizuku and root backends: drive the device via Shizuku or root (`su`) without enabling the accessibility service; prompts to choose a backend on first enable (Settings → Assistant → Local tools → Phone Use → Execution method; non-ASCII text is pasted via clipboard, which some apps may ignore).
  - Configurable blocked apps: removes upstream's hard-coded payment/banking blocklist (including WeChat); nothing is blocked by default, pick apps to block in Settings → Assistant → Local tools → Phone Use → Blocked apps.
- **Startup Tasks**
  - Added "Startup Tasks" to the root Settings page. Configure a default workspace and add commands triggered on every launch, daily first launch, weekly first launch, or once. Local workspaces reuse background shell execution and foreground keep-alive (useful for starting local MCP servers on launch), with manual run, stop, and live log viewing.
- **DeepSeek Web Search**
  - Added DeepSeek Web under Settings → Search Service for free web search via in-app web login, with source extraction and a customizable search tool prompt passed to the main model.
- **Home Prompt**
  - Configure a custom JS script under Settings → Preferences → UI → Home Prompt to show a custom image and phrase in the center of a new empty chat (tap to fill the input). Supports light/dark images, cached silent refresh, and Rive (`.riv`) animations.
- **In-app Updates & Proxy**
  - Update checks point to this repository's Releases, with an optional GitHub proxy domain under Settings → Preferences → Network → Update Proxy Domain for both version checks and APK downloads.
- **Firebase Removed**
  - Removed Firebase Analytics and Crashlytics; no usage data is reported and no `google-services.json` is needed to build.
- **Sponsors & Ads Removed**
  - Removed all built-in commercial sponsor providers, the recommended providers sheet, the Donate page and 100-launch sponsor prompt, affiliate links/headers, and sponsor assets, keeping only official model vendors and general aggregators.

## 🛠️ Development

Open the project in [Android Studio](https://developer.android.com/studio). No `google-services.json` is
needed (the requirement from upstream's README does not apply here).

```bash
# Build the APK
./gradlew assembleGithubRelease
```

Tech stack (same as upstream):

- [Kotlin](https://kotlinlang.org/)
- [Koin](https://insert-koin.io/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [Room](https://developer.android.com/training/data-storage/room)
- [Coil](https://coil-kt.github.io/coil/)
- [Material 3 Expressive](https://m3.material.io/)
- [Navigation 3](https://developer.android.com/guide/navigation/navigation-3)
- [OkHttp](https://square.github.io/okhttp/)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)

### Build and sync with upstream

CI lives in `.github/workflows/build.yml`: pushes to `master` produce an APK artifact, and a `v*` tag also
publishes a prerelease.

```bash
git fetch upstream
git merge upstream/master
```

## 📄 License

Licensed under the [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0), same as upstream.
