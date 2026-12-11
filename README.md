# @capgo/capacitor-app-update

<a href="https://capgo.app/?ref=plugin_app_update"><img src="https://capgo.app/readme-banner.svg?repo=Cap-go/capacitor-app-update" alt="Capgo - Build Capacitor apps with AI, ship updates instantly" /></a>

<div align="center">
  <p><b>Capgo</b>: push fixes to your Capacitor users in minutes, build signed iOS and Android apps without a Mac, and roll back in one click.</p>
  <h2><a href="https://capgo.app/register/?ref=plugin_app_update">➡️ Get started for free</a></h2>
  <p>14-day unlimited free trial. No credit card required</p>
</div>

> 🤖 **Building with an AI coding agent?** Install [Capgo skills](https://capgo.app/skills/?ref=plugin_app_update) so Claude Code, Codex, Cursor, Copilot, or Gemini CLI know how to install and use `@capgo/capacitor-app-update` in your Capacitor app: `npx skills add Cap-go/capgo-skills`. Then ask your agent: *"Add @capgo/capacitor-app-update to my Capacitor app and wire it up."* [Agent setup guides](https://capgo.app/agents/?ref=plugin_app_update) · [Hosted MCP](https://capgo.app/docs/ai/mcp/?ref=plugin_app_update)

Capacitor 9 plugin for **native Google Play In-App Updates** (immediate and flexible flows) on Android and **Apple App Store version checks & redirects** on iOS.

## Built and maintained with AI

We build, improve and fix our plugins with heavy use of AI, so issues usually get fixed in under a day and pull requests get feedback the same day. A human still reviews, tests and merges 50+ pull requests daily.

- Most plugin issues get a fix pull request the same day, often within a couple of hours, and are usually resolved in one to two days.
- Every pull request goes through our AI review system, usually within minutes.
- Our AI pre-checks tests, code review, conventions and security, then a human reviews, tests and merges.
- A human, Martin, reviews, tests and merges 50+ pull requests every day.
- In the last 90 days, 95% of plugin issues were resolved.

[Learn more about how we build with AI](https://capgo.app/docs/plugins/ai-engineering/)

## Native Store Updates vs. Instant Live Updates (OTA)

`@capgo/capacitor-app-update` and [`@capgo/capacitor-updater`](https://capgo.app/docs/plugins/updater/?ref=plugin_app_update) solve two complementary parts of mobile app delivery — most production Capacitor apps use **both** together:

| Use case | `@capgo/capacitor-app-update` (Native Store Updates) | `@capgo/capacitor-updater` (Capgo Live Updates / OTA) |
| --- | --- | --- |
| **What it updates** | Native binary (`IPA` / `AAB`), native SDKs, Capacitor plugins, permissions, `Info.plist` / `AndroidManifest.xml` | Web bundle (`HTML`, `CSS`, `JS`, assets, bug fixes, UI tweaks) |
| **Store review required?** | Yes — users install the new release from Google Play or Apple App Store | **No** — ships directly to users in seconds without App Store / Play Store review |
| **User experience** | Google Play immediate/flexible in-app prompt on Android; App Store redirect on iOS | Silent background download & instant reload with automatic rollback |
| **Best used when** | You ship a new native dependency, Capacitor major upgrade, or require a minimum native version | You want instant hotfixes, feature rollouts, or daily releases |

> 💡 **Pro tip:** Pair `@capgo/capacitor-app-update` to prompt users onto your latest native binary when native plugins change, and use [**Capgo Live Updates (`@capgo/capacitor-updater`)**](https://capgo.app/?ref=plugin_app_update) to ship everyday JS/CSS fixes instantly without waiting on store review.

## Migrating from `@capawesome/capacitor-app-update`

`@capgo/capacitor-app-update` is a drop-in API-compatible replacement for `@capawesome/capacitor-app-update` on Capacitor 9:

1. Swap the package:

```bash
npm uninstall @capawesome/capacitor-app-update
npm install @capgo/capacitor-app-update
npx cap sync
```

2. Update your import path:

```diff
- import { AppUpdate, AppUpdateAvailability, AppUpdateResultCode, FlexibleUpdateInstallStatus } from '@capawesome/capacitor-app-update';
+ import { AppUpdate, AppUpdateAvailability, AppUpdateResultCode, FlexibleUpdateInstallStatus } from '@capgo/capacitor-app-update';
```

All core methods (`getAppUpdateInfo`, `openAppStore`, `performImmediateUpdate`, `startFlexibleUpdate`, `completeFlexibleUpdate`, `addListener('onFlexibleUpdateStateChange', ...)`) and enum values match directly.

## Compatibility

| Plugin version | Capacitor compatibility | Maintained |
| -------------- | ----------------------- | ---------- |
| v9.\*.\* | v9.\*.\* | ✅ |
| v8.\*.\* | v8.\*.\* | On demand |
| v7.\*.\* | v7.\*.\* | On demand |
| v6.\*.\* | v6.\*.\* | On demand |

- Requires Capacitor 9 (Node.js 24+, iOS 16+, Android `minSdk 26` / `compileSdk 37`).
- Full docs: [https://capgo.app/docs/plugins/app-update/](https://capgo.app/docs/plugins/app-update/)

## Install

You can use our AI-Assisted Setup to install the plugin. Add the Capgo skills to your AI tool using the following command:

```bash
npx skills add https://github.com/cap-go/capacitor-skills --skill capacitor-plugins
```

Then use the following prompt:

```text
Use the `capacitor-plugins` skill from `cap-go/capacitor-skills` to install the `@capgo/capacitor-app-update` plugin in my project.
```

Or install manually:

```bash
npm install @capgo/capacitor-app-update
npx cap sync
```

## Usage

### Check for a store update

```typescript
import { AppUpdate, AppUpdateAvailability } from '@capgo/capacitor-app-update';

const info = await AppUpdate.getAppUpdateInfo({ country: 'US' });

if (info.updateAvailability === AppUpdateAvailability.UPDATE_AVAILABLE) {
  console.log('Current version:', info.currentVersionName, info.currentVersionCode);
  console.log('Available version:', info.availableVersionName ?? info.availableVersionCode);
}
```

### Force an immediate update (Android) or open the App Store (iOS)

```typescript
import { Capacitor } from '@capacitor/core';
import { AppUpdate, AppUpdateAvailability } from '@capgo/capacitor-app-update';

const info = await AppUpdate.getAppUpdateInfo();

if (info.updateAvailability === AppUpdateAvailability.UPDATE_AVAILABLE) {
  if (Capacitor.getPlatform() === 'android' && info.immediateUpdateAllowed) {
    await AppUpdate.performImmediateUpdate();
  } else {
    await AppUpdate.openAppStore();
  }
}
```

### Run a flexible background update with progress events (Android)

```typescript
import {
  AppUpdate,
  AppUpdateAvailability,
  AppUpdateResultCode,
  FlexibleUpdateInstallStatus,
} from '@capgo/capacitor-app-update';

const info = await AppUpdate.getAppUpdateInfo();

if (info.updateAvailability === AppUpdateAvailability.UPDATE_AVAILABLE && info.flexibleUpdateAllowed) {
  const listener = await AppUpdate.addListener('onFlexibleUpdateStateChange', async (state) => {
    if (state.installStatus === FlexibleUpdateInstallStatus.DOWNLOADING) {
      console.log(`Downloading: ${state.bytesDownloaded ?? 0} / ${state.totalBytesToDownload ?? 0}`);
    } else if (state.installStatus === FlexibleUpdateInstallStatus.DOWNLOADED) {
      await AppUpdate.completeFlexibleUpdate();
      await listener.remove();
    }
  });

  const result = await AppUpdate.startFlexibleUpdate();
  if (result.code !== AppUpdateResultCode.OK) {
    await listener.remove();
  }
}
```

## Platform Notes

- **Android:** Powered by Google Play In-App Updates (`com.google.android.play:app-update:2.1.0`). In-app update flows only trigger when the app is installed from Google Play (including Internal App Sharing or Internal Testing tracks) with a lower `versionCode` than the release published on Play Console. `openAppStore()` launches `market://details?id=<packageName>` and falls back to `https://play.google.com/store/apps/details?id=<packageName>`.
- **iOS:** Queries Apple's iTunes Lookup API (`https://itunes.apple.com/lookup?bundleId=<bundleId>`) and compares semantic versions against `CFBundleShortVersionString`. Pass `country` if your app is only published in specific storefronts. `openAppStore()` opens `https://apps.apple.com/app/id<appId>` using the provided `appId`, the `trackId` cached by `getAppUpdateInfo()`, or an automatic lookup.
- **Web:** Gracefully resolves with `AppUpdateAvailability.UPDATE_NOT_AVAILABLE` and `AppUpdateResultCode.NOT_AVAILABLE` so cross-platform code does not crash in the browser.

## Example App

The `example-app/` folder is linked via `file:..` for validating native wiring during development.

## API

<!-- capgo-related-plugins:start -->
## Related Capgo Plugins

### Need more features? Full-suite Capgo plugins

This plugin is a focused, lightweight package. If you need a broader native feature set in one plugin:

- [`@capgo/capacitor-updater`](https://github.com/Cap-go/capacitor-updater) ([docs](https://capgo.app/docs/)) — Need more than native Play Store / App Store updates? `@capgo/capacitor-updater` includes the same native store update APIs (`getAppUpdateInfo`, `performImmediateUpdate`, `startFlexibleUpdate`) plus instant OTA Live Updates for JS/HTML/CSS, channels, rollbacks, and delta updates.

### Looking for a smaller, single-purpose plugin?

If you only need one isolated capability from this plugin without the full feature set:

- [`@capgo/capacitor-native-market`](https://github.com/Cap-go/capacitor-native-market) ([docs](https://capgo.app/docs/plugins/native-market/)) — Focused alternative if you only need Opening Google Play Store and Apple App Store app listings (`openAppStore` in `app-update` vs `openStoreListing` + `openDevPage`/`openCollection`/`search` in `native-market`). Lightweight store deep-linking plugin (including developer pages, collections, and store search) with zero Play In-App Update SDK dependency.

### Complementary Capgo plugins

- [`@capgo/capacitor-in-app-review`](https://github.com/Cap-go/capacitor-in-app-review) ([docs](https://capgo.app/docs/plugins/in-app-review/)) — Native in-app rating & review prompt (`SKStoreReviewController` / Play In-App Review) without leaving the app. Use instead of deep-linking users out to the store listing via `capacitor-native-market`.
- [`@capgo/capacitor-android-inline-install`](https://github.com/Cap-go/capacitor-android-inline-install) ([docs](https://capgo.app/docs/plugins/android-inline-install/)) — Google Play Inline Install bottom-sheet overlay to install promoted apps without leaving your app (Android). In-app Play Store install sheet alternative to redirecting externally via `capacitor-native-market`.

<!-- capgo-related-plugins:end -->

<docgen-index>

* [`getAppUpdateInfo(...)`](#getappupdateinfo)
* [`openAppStore(...)`](#openappstore)
* [`performImmediateUpdate()`](#performimmediateupdate)
* [`startFlexibleUpdate()`](#startflexibleupdate)
* [`completeFlexibleUpdate()`](#completeflexibleupdate)
* [`addListener('onFlexibleUpdateStateChange', ...)`](#addlisteneronflexibleupdatestatechange-)
* [`removeAllListeners()`](#removealllisteners)
* [`getPluginVersion()`](#getpluginversion)
* [Interfaces](#interfaces)
* [Enums](#enums)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

Native Google Play In-App Updates and Apple App Store update check plugin API.

### getAppUpdateInfo(...)

```typescript
getAppUpdateInfo(options?: GetAppUpdateInfoOptions | undefined) => Promise<AppUpdateInfo>
```

Fetch information about the installed version and whether a newer native store version is available.

On Android, this queries Google Play In-App Updates (`AppUpdateManager`).
On iOS, this queries the Apple iTunes Lookup API and compares semantic versions.

| Param         | Type                                                                        |
| ------------- | --------------------------------------------------------------------------- |
| **`options`** | <code><a href="#getappupdateinfooptions">GetAppUpdateInfoOptions</a></code> |

**Returns:** <code>Promise&lt;<a href="#appupdateinfo">AppUpdateInfo</a>&gt;</code>

**Since:** 9.0.0

--------------------


### openAppStore(...)

```typescript
openAppStore(options?: OpenAppStoreOptions | undefined) => Promise<void>
```

Open the app's native store page in Google Play Store (Android) or Apple App Store (iOS).

| Param         | Type                                                                |
| ------------- | ------------------------------------------------------------------- |
| **`options`** | <code><a href="#openappstoreoptions">OpenAppStoreOptions</a></code> |

**Since:** 9.0.0

--------------------


### performImmediateUpdate()

```typescript
performImmediateUpdate() => Promise<AppUpdateResult>
```

Start a blocking Google Play immediate in-app update flow.

Call `getAppUpdateInfo()` before calling this method.
Only supported on Android; returns <a href="#appupdateresultcode">`AppUpdateResultCode.NOT_AVAILABLE`</a> on iOS and Web.

**Returns:** <code>Promise&lt;<a href="#appupdateresult">AppUpdateResult</a>&gt;</code>

**Since:** 9.0.0

--------------------


### startFlexibleUpdate()

```typescript
startFlexibleUpdate() => Promise<AppUpdateResult>
```

Start a background Google Play flexible in-app update flow.

Subscribe to `onFlexibleUpdateStateChange` to track download progress and call
`completeFlexibleUpdate()` once `installStatus` becomes <a href="#flexibleupdateinstallstatus">`FlexibleUpdateInstallStatus.DOWNLOADED`</a>.
Call `getAppUpdateInfo()` before calling this method.
Only supported on Android; returns <a href="#appupdateresultcode">`AppUpdateResultCode.NOT_AVAILABLE`</a> on iOS and Web.

**Returns:** <code>Promise&lt;<a href="#appupdateresult">AppUpdateResult</a>&gt;</code>

**Since:** 9.0.0

--------------------


### completeFlexibleUpdate()

```typescript
completeFlexibleUpdate() => Promise<void>
```

Trigger installation of a downloaded Google Play flexible update.

Only supported on Android.

**Since:** 9.0.0

--------------------


### addListener('onFlexibleUpdateStateChange', ...)

```typescript
addListener(eventName: 'onFlexibleUpdateStateChange', listenerFunc: (state: FlexibleUpdateState) => void) => Promise<PluginListenerHandle>
```

Listen for progress and status changes during an Android flexible in-app update.

Only available on Android.

| Param              | Type                                                                                    |
| ------------------ | --------------------------------------------------------------------------------------- |
| **`eventName`**    | <code>'onFlexibleUpdateStateChange'</code>                                              |
| **`listenerFunc`** | <code>(state: <a href="#flexibleupdatestate">FlexibleUpdateState</a>) =&gt; void</code> |

**Returns:** <code>Promise&lt;<a href="#pluginlistenerhandle">PluginListenerHandle</a>&gt;</code>

**Since:** 9.0.0

--------------------


### removeAllListeners()

```typescript
removeAllListeners() => Promise<void>
```

Remove all listeners registered for this plugin.

**Since:** 9.0.0

--------------------


### getPluginVersion()

```typescript
getPluginVersion() => Promise<{ version: string; }>
```

Return the native/web plugin implementation version string.

**Returns:** <code>Promise&lt;{ version: string; }&gt;</code>

**Since:** 9.0.0

--------------------


### Interfaces


#### AppUpdateInfo

Information about the currently installed version and any available native store update.

| Prop                              | Type                                                                                | Description                                                                                                                          |
| --------------------------------- | ----------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------ |
| **`currentVersionCode`**          | <code>string</code>                                                                 | The current version code (`versionCode` on Android, `CFBundleVersion` on iOS).                                                       |
| **`currentVersionName`**          | <code>string</code>                                                                 | The current human-readable version name (`versionName` on Android, `CFBundleShortVersionString` on iOS).                             |
| **`availableVersionCode`**        | <code>string</code>                                                                 | The available version code reported by Google Play In-App Updates. Only available on Android when an update is available.            |
| **`availableVersionName`**        | <code>string</code>                                                                 | The available version name reported by the Apple App Store Lookup API. Only available on iOS when the app is found in the App Store. |
| **`availableVersionReleaseDate`** | <code>string</code>                                                                 | ISO 8601 release date of the available version from the Apple App Store. Only available on iOS.                                      |
| **`updateAvailability`**          | <code><a href="#appupdateavailability">AppUpdateAvailability</a></code>             | Whether a store update is available, not available, or already in progress.                                                          |
| **`updatePriority`**              | <code>number</code>                                                                 | Update priority (`0` through `5`) configured in Google Play Console. Only available on Android.                                      |
| **`immediateUpdateAllowed`**      | <code>boolean</code>                                                                | Whether a blocking immediate in-app update is allowed. Only available on Android.                                                    |
| **`flexibleUpdateAllowed`**       | <code>boolean</code>                                                                | Whether a background flexible in-app update is allowed. Only available on Android.                                                   |
| **`clientVersionStalenessDays`**  | <code>number</code>                                                                 | Number of days since the Google Play Store app on the device became aware of an update. Only available on Android.                   |
| **`installStatus`**               | <code><a href="#flexibleupdateinstallstatus">FlexibleUpdateInstallStatus</a></code> | Current installation status of a flexible in-app update. Only available on Android.                                                  |
| **`minimumOsVersion`**            | <code>string</code>                                                                 | Minimum iOS version required by the available App Store release. Only available on iOS.                                              |


#### GetAppUpdateInfoOptions

Options for checking native store update availability.

| Prop          | Type                | Description                                                                                                                            |
| ------------- | ------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| **`country`** | <code>string</code> | Two-letter ISO 3166-1 alpha-2 country code used for the Apple App Store lookup (for example, `'US'` or `'DE'`). Only available on iOS. |


#### OpenAppStoreOptions

Options for opening the native app store listing.

| Prop          | Type                | Description                                                                                                                                                                                                                                                                                               |
| ------------- | ------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **`appId`**   | <code>string</code> | The numeric Apple App Store ID on iOS (for example, `'1234567890'`), or an optional Android package ID override. On iOS, if omitted, the plugin uses the `trackId` cached from `getAppUpdateInfo()` or performs an iTunes Lookup. On Android, if omitted, the current application's package name is used. |
| **`country`** | <code>string</code> | Two-letter ISO 3166-1 alpha-2 country code for the Apple App Store URL (for example, `'US'` or `'FR'`). Only available on iOS.                                                                                                                                                                            |


#### AppUpdateResult

Result returned by `performImmediateUpdate()` and `startFlexibleUpdate()`.

| Prop       | Type                                                                | Description                                            |
| ---------- | ------------------------------------------------------------------- | ------------------------------------------------------ |
| **`code`** | <code><a href="#appupdateresultcode">AppUpdateResultCode</a></code> | Status code describing the outcome of the update flow. |


#### PluginListenerHandle

| Prop         | Type                                      |
| ------------ | ----------------------------------------- |
| **`remove`** | <code>() =&gt; Promise&lt;void&gt;</code> |


#### FlexibleUpdateState

Progress and status payload emitted by the `onFlexibleUpdateStateChange` event on Android.

| Prop                       | Type                                                                                | Description                                         |
| -------------------------- | ----------------------------------------------------------------------------------- | --------------------------------------------------- |
| **`installStatus`**        | <code><a href="#flexibleupdateinstallstatus">FlexibleUpdateInstallStatus</a></code> | Current installation status of the flexible update. |
| **`bytesDownloaded`**      | <code>number</code>                                                                 | Number of bytes downloaded so far.                  |
| **`totalBytesToDownload`** | <code>number</code>                                                                 | Total number of bytes to download.                  |


### Enums


#### AppUpdateAvailability

| Members                    | Value          | Description                                             |
| -------------------------- | -------------- | ------------------------------------------------------- |
| **`UNKNOWN`**              | <code>0</code> | Update availability could not be determined.            |
| **`UPDATE_NOT_AVAILABLE`** | <code>1</code> | No update is currently available.                       |
| **`UPDATE_AVAILABLE`**     | <code>2</code> | An update is available from the store.                  |
| **`UPDATE_IN_PROGRESS`**   | <code>3</code> | An immediate or flexible update is already in progress. |


#### FlexibleUpdateInstallStatus

| Members           | Value           | Description                                                                            |
| ----------------- | --------------- | -------------------------------------------------------------------------------------- |
| **`UNKNOWN`**     | <code>0</code>  | Unknown install state.                                                                 |
| **`PENDING`**     | <code>1</code>  | Download of the update is pending and will be processed soon.                          |
| **`DOWNLOADING`** | <code>2</code>  | Download of the update is in progress.                                                 |
| **`INSTALLING`**  | <code>3</code>  | The update is currently being installed.                                               |
| **`INSTALLED`**   | <code>4</code>  | The update has been installed.                                                         |
| **`FAILED`**      | <code>5</code>  | The update download or installation failed.                                            |
| **`CANCELED`**    | <code>6</code>  | The update was canceled by the user.                                                   |
| **`DOWNLOADED`**  | <code>11</code> | The update has been downloaded and is ready to install via `completeFlexibleUpdate()`. |


#### AppUpdateResultCode

| Members             | Value          | Description                                                                                |
| ------------------- | -------------- | ------------------------------------------------------------------------------------------ |
| **`OK`**            | <code>0</code> | The user accepted the update or the flow completed successfully.                           |
| **`CANCELED`**      | <code>1</code> | The user canceled or dismissed the update dialog.                                          |
| **`FAILED`**        | <code>2</code> | The update flow failed due to an error.                                                    |
| **`NOT_AVAILABLE`** | <code>3</code> | No update is currently available or the flow is unavailable on this platform.              |
| **`NOT_ALLOWED`**   | <code>4</code> | The requested update type (immediate or flexible) is not allowed for the available update. |
| **`INFO_MISSING`**  | <code>5</code> | App update info has not been fetched yet. Call `getAppUpdateInfo()` first.                 |

</docgen-api>
