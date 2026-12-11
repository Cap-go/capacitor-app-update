import './style.css';

import { Capacitor } from '@capacitor/core';
import { AppUpdate } from '@capgo/capacitor-app-update';

// @capgo/capacitor-updater has no Capacitor 9 release yet. No-op stand-in for the example app until it does.
const CapacitorUpdater = {
  notifyAppReady: async () => undefined,
};

const output = document.getElementById('plugin-output');
const countryInput = document.getElementById('country-input');
const appIdInput = document.getElementById('app-id-input');
const getUpdateInfoButton = document.getElementById('get-update-info');
const openStoreButton = document.getElementById('open-store');
const immediateUpdateButton = document.getElementById('immediate-update');
const flexibleUpdateButton = document.getElementById('flexible-update');
const completeFlexibleButton = document.getElementById('complete-flexible');
const versionButton = document.getElementById('get-version');

const setOutput = (value) => {
  output.textContent = typeof value === 'string' ? value : JSON.stringify(value, null, 2);
};

if (Capacitor.isNativePlatform()) {
  void CapacitorUpdater.notifyAppReady().catch((error) => {
    console.error('CapacitorUpdater.notifyAppReady failed', error);
  });
}

void AppUpdate.addListener('onFlexibleUpdateStateChange', (state) => {
  setOutput({ event: 'onFlexibleUpdateStateChange', state });
});

getUpdateInfoButton.addEventListener('click', async () => {
  try {
    const country = countryInput.value.trim() || undefined;
    const result = await AppUpdate.getAppUpdateInfo(country ? { country } : undefined);
    setOutput(result);
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});

openStoreButton.addEventListener('click', async () => {
  try {
    const appId = appIdInput.value.trim() || undefined;
    const country = countryInput.value.trim() || undefined;
    await AppUpdate.openAppStore({ appId, country });
    setOutput('Opened native store.');
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});

immediateUpdateButton.addEventListener('click', async () => {
  try {
    const result = await AppUpdate.performImmediateUpdate();
    setOutput(result);
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});

flexibleUpdateButton.addEventListener('click', async () => {
  try {
    const result = await AppUpdate.startFlexibleUpdate();
    setOutput(result);
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});

completeFlexibleButton.addEventListener('click', async () => {
  try {
    await AppUpdate.completeFlexibleUpdate();
    setOutput('Triggered flexible update completion.');
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});

versionButton.addEventListener('click', async () => {
  try {
    const result = await AppUpdate.getPluginVersion();
    setOutput(result);
  } catch (error) {
    setOutput(`Error: ${error?.message ?? error}`);
  }
});
