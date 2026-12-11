import type { PluginListenerHandle } from '@capacitor/core';

/**
 * Availability status of a native store update.
 */
export enum AppUpdateAvailability {
  /**
   * Update availability could not be determined.
   */
  UNKNOWN = 0,
  /**
   * No update is currently available.
   */
  UPDATE_NOT_AVAILABLE = 1,
  /**
   * An update is available from the store.
   */
  UPDATE_AVAILABLE = 2,
  /**
   * An immediate or flexible update is already in progress.
   */
  UPDATE_IN_PROGRESS = 3,
}

/**
 * Outcome code returned after attempting an in-app update flow.
 */
export enum AppUpdateResultCode {
  /**
   * The user accepted the update or the flow completed successfully.
   */
  OK = 0,
  /**
   * The user canceled or dismissed the update dialog.
   */
  CANCELED = 1,
  /**
   * The update flow failed due to an error.
   */
  FAILED = 2,
  /**
   * No update is currently available or the flow is unavailable on this platform.
   */
  NOT_AVAILABLE = 3,
  /**
   * The requested update type (immediate or flexible) is not allowed for the available update.
   */
  NOT_ALLOWED = 4,
  /**
   * App update info has not been fetched yet. Call `getAppUpdateInfo()` first.
   */
  INFO_MISSING = 5,
}

/**
 * Installation state reported during an Android flexible in-app update.
 */
export enum FlexibleUpdateInstallStatus {
  /**
   * Unknown install state.
   */
  UNKNOWN = 0,
  /**
   * Download of the update is pending and will be processed soon.
   */
  PENDING = 1,
  /**
   * Download of the update is in progress.
   */
  DOWNLOADING = 2,
  /**
   * The update is currently being installed.
   */
  INSTALLING = 3,
  /**
   * The update has been installed.
   */
  INSTALLED = 4,
  /**
   * The update download or installation failed.
   */
  FAILED = 5,
  /**
   * The update was canceled by the user.
   */
  CANCELED = 6,
  /**
   * The update has been downloaded and is ready to install via `completeFlexibleUpdate()`.
   */
  DOWNLOADED = 11,
}

/**
 * Options for checking native store update availability.
 */
export interface GetAppUpdateInfoOptions {
  /**
   * Two-letter ISO 3166-1 alpha-2 country code used for the Apple App Store lookup (for example, `'US'` or `'DE'`).
   *
   * Only available on iOS.
   */
  country?: string;
}

/**
 * Options for opening the native app store listing.
 */
export interface OpenAppStoreOptions {
  /**
   * The numeric Apple App Store ID on iOS (for example, `'1234567890'`), or an optional Android package ID override.
   *
   * On iOS, if omitted, the plugin uses the `trackId` cached from `getAppUpdateInfo()` or performs an iTunes Lookup.
   * On Android, if omitted, the current application's package name is used.
   */
  appId?: string;
  /**
   * Two-letter ISO 3166-1 alpha-2 country code for the Apple App Store URL (for example, `'US'` or `'FR'`).
   *
   * Only available on iOS.
   */
  country?: string;
}

/**
 * Information about the currently installed version and any available native store update.
 */
export interface AppUpdateInfo {
  /**
   * The current version code (`versionCode` on Android, `CFBundleVersion` on iOS).
   */
  currentVersionCode: string;
  /**
   * The current human-readable version name (`versionName` on Android, `CFBundleShortVersionString` on iOS).
   */
  currentVersionName: string;
  /**
   * The available version code reported by Google Play In-App Updates.
   *
   * Only available on Android when an update is available.
   */
  availableVersionCode?: string;
  /**
   * The available version name reported by the Apple App Store Lookup API.
   *
   * Only available on iOS when the app is found in the App Store.
   */
  availableVersionName?: string;
  /**
   * ISO 8601 release date of the available version from the Apple App Store.
   *
   * Only available on iOS.
   */
  availableVersionReleaseDate?: string;
  /**
   * Whether a store update is available, not available, or already in progress.
   */
  updateAvailability: AppUpdateAvailability;
  /**
   * Update priority (`0` through `5`) configured in Google Play Console.
   *
   * Only available on Android.
   */
  updatePriority?: number;
  /**
   * Whether a blocking immediate in-app update is allowed.
   *
   * Only available on Android.
   */
  immediateUpdateAllowed?: boolean;
  /**
   * Whether a background flexible in-app update is allowed.
   *
   * Only available on Android.
   */
  flexibleUpdateAllowed?: boolean;
  /**
   * Number of days since the Google Play Store app on the device became aware of an update.
   *
   * Only available on Android.
   */
  clientVersionStalenessDays?: number;
  /**
   * Current installation status of a flexible in-app update.
   *
   * Only available on Android.
   */
  installStatus?: FlexibleUpdateInstallStatus;
  /**
   * Minimum iOS version required by the available App Store release.
   *
   * Only available on iOS.
   */
  minimumOsVersion?: string;
}

/**
 * Result returned by `performImmediateUpdate()` and `startFlexibleUpdate()`.
 */
export interface AppUpdateResult {
  /**
   * Status code describing the outcome of the update flow.
   */
  code: AppUpdateResultCode;
}

/**
 * Progress and status payload emitted by the `onFlexibleUpdateStateChange` event on Android.
 */
export interface FlexibleUpdateState {
  /**
   * Current installation status of the flexible update.
   */
  installStatus: FlexibleUpdateInstallStatus;
  /**
   * Number of bytes downloaded so far.
   */
  bytesDownloaded?: number;
  /**
   * Total number of bytes to download.
   */
  totalBytesToDownload?: number;
}

/**
 * Native Google Play In-App Updates and Apple App Store update check plugin API.
 */
export interface AppUpdatePlugin {
  /**
   * Fetch information about the installed version and whether a newer native store version is available.
   *
   * On Android, this queries Google Play In-App Updates (`AppUpdateManager`).
   * On iOS, this queries the Apple iTunes Lookup API and compares semantic versions.
   *
   * @since 9.0.0
   */
  getAppUpdateInfo(options?: GetAppUpdateInfoOptions): Promise<AppUpdateInfo>;

  /**
   * Open the app's native store page in Google Play Store (Android) or Apple App Store (iOS).
   *
   * @since 9.0.0
   */
  openAppStore(options?: OpenAppStoreOptions): Promise<void>;

  /**
   * Start a blocking Google Play immediate in-app update flow.
   *
   * Call `getAppUpdateInfo()` before calling this method.
   * Only supported on Android; returns `AppUpdateResultCode.NOT_AVAILABLE` on iOS and Web.
   *
   * @since 9.0.0
   */
  performImmediateUpdate(): Promise<AppUpdateResult>;

  /**
   * Start a background Google Play flexible in-app update flow.
   *
   * Subscribe to `onFlexibleUpdateStateChange` to track download progress and call
   * `completeFlexibleUpdate()` once `installStatus` becomes `FlexibleUpdateInstallStatus.DOWNLOADED`.
   * Call `getAppUpdateInfo()` before calling this method.
   * Only supported on Android; returns `AppUpdateResultCode.NOT_AVAILABLE` on iOS and Web.
   *
   * @since 9.0.0
   */
  startFlexibleUpdate(): Promise<AppUpdateResult>;

  /**
   * Trigger installation of a downloaded Google Play flexible update.
   *
   * Only supported on Android.
   *
   * @since 9.0.0
   */
  completeFlexibleUpdate(): Promise<void>;

  /**
   * Listen for progress and status changes during an Android flexible in-app update.
   *
   * Only available on Android.
   *
   * @since 9.0.0
   */
  addListener(
    eventName: 'onFlexibleUpdateStateChange',
    listenerFunc: (state: FlexibleUpdateState) => void,
  ): Promise<PluginListenerHandle>;

  /**
   * Remove all listeners registered for this plugin.
   *
   * @since 9.0.0
   */
  removeAllListeners(): Promise<void>;

  /**
   * Return the native/web plugin implementation version string.
   *
   * @since 9.0.0
   */
  getPluginVersion(): Promise<{ version: string }>;
}
