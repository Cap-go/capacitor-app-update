import { WebPlugin } from '@capacitor/core';

import { AppUpdateAvailability, AppUpdateResultCode } from './definitions';
import type { AppUpdateInfo, AppUpdatePlugin, AppUpdateResult } from './definitions';

export class AppUpdateWeb extends WebPlugin implements AppUpdatePlugin {
  async getAppUpdateInfo(): Promise<AppUpdateInfo> {
    return {
      currentVersionCode: '',
      currentVersionName: '',
      updateAvailability: AppUpdateAvailability.UPDATE_NOT_AVAILABLE,
    };
  }

  async openAppStore(): Promise<void> {
    return;
  }

  async performImmediateUpdate(): Promise<AppUpdateResult> {
    return {
      code: AppUpdateResultCode.NOT_AVAILABLE,
    };
  }

  async startFlexibleUpdate(): Promise<AppUpdateResult> {
    return {
      code: AppUpdateResultCode.NOT_AVAILABLE,
    };
  }

  async completeFlexibleUpdate(): Promise<void> {
    return;
  }

  async getPluginVersion(): Promise<{ version: string }> {
    return {
      version: 'web',
    };
  }
}
