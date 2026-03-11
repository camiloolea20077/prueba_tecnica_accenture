import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { FirebaseApp, initializeApp } from 'firebase/app';
import {
  getRemoteConfig,
  fetchAndActivate,
  getValue,
  RemoteConfig
} from 'firebase/remote-config';
import { environment } from '../../../environments/environment';

export interface FeatureFlags {
  /** Shows a productivity stats panel on the home screen */
  showStatsPanel: boolean;
  /** Enables task descriptions (optional extra field) */
  enableTaskDescription: boolean;
  /** Enables dark mode toggle in the UI */
  enableDarkModeToggle: boolean;
}

const DEFAULTS: FeatureFlags = {
  showStatsPanel: false,
  enableTaskDescription: true,
  enableDarkModeToggle: false
};

@Injectable({ providedIn: 'root' })
export class RemoteConfigService {

  private app!: FirebaseApp;
  private remoteConfig!: RemoteConfig;

  private readonly _flags$ = new BehaviorSubject<FeatureFlags>(DEFAULTS);
  readonly flags$: Observable<FeatureFlags> = this._flags$.asObservable();

  async initialize(): Promise<void> {
    try {
      this.app = initializeApp(environment.firebase);
      this.remoteConfig = getRemoteConfig(this.app);

      // Cache expiration: 1 hour in production, 0 in dev for fast iteration
      this.remoteConfig.settings = {
        minimumFetchIntervalMillis: environment.production ? 3600000 : 0,
        fetchTimeoutMillis: 10000
      };

      // Local defaults — app works even without network
      this.remoteConfig.defaultConfig = {
        showStatsPanel: 'false',
        enableTaskDescription: 'true',
        enableDarkModeToggle: 'false'
      };

      await fetchAndActivate(this.remoteConfig);
      this.applyFlags();
    } catch (err) {
      console.warn('[RemoteConfig] Using default flags. Error:', err);
    }
  }

  private applyFlags(): void {
    const flags: FeatureFlags = {
      showStatsPanel:       getValue(this.remoteConfig, 'showStatsPanel').asBoolean(),
      enableTaskDescription: getValue(this.remoteConfig, 'enableTaskDescription').asBoolean(),
      enableDarkModeToggle:  getValue(this.remoteConfig, 'enableDarkModeToggle').asBoolean()
    };
    this._flags$.next(flags);
  }

  getFlag<K extends keyof FeatureFlags>(key: K): FeatureFlags[K] {
    return this._flags$.getValue()[key];
  }
}
