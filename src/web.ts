import { CapacitorException, WebPlugin } from '@capacitor/core';
import type { ExceptionCode, ListenerCallback, PluginListenerHandle } from '@capacitor/core';
import ClaritySDK from '@microsoft/clarity';

import type { ClarityPlugin, InitializeOptions } from './definitions';
import { boolean, invalid, logLevel, tagValues, text } from './validation';

// randomUUID exists only in secure contexts; getRandomValues works everywhere.
function anonymousId(): string {
  if (typeof window.crypto.randomUUID === 'function') return window.crypto.randomUUID();
  const bytes = window.crypto.getRandomValues(new Uint8Array(16));
  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  const hex = Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
  return `${hex.slice(0, 8)}-${hex.slice(8, 12)}-${hex.slice(12, 16)}-${hex.slice(16, 20)}-${hex.slice(20)}`;
}

export class ClarityWeb extends WebPlugin implements ClarityPlugin {
  private projectId?: string;
  private customUserId?: string;
  private customSessionId?: string;

  async initialize(options: InitializeOptions): Promise<void> {
    const projectId = text(options?.projectId, 'projectId');
    if (!/^[a-zA-Z0-9]+$/.test(projectId)) invalid('projectId must be alphanumeric.');
    logLevel(options?.logLevel);
    if (this.projectId)
      throw new CapacitorException('Clarity is already initialized.', 'ALREADY_INITIALIZED' as ExceptionCode);
    if (typeof window === 'undefined' || typeof document === 'undefined') {
      throw this.unavailable('Clarity requires a browser document.');
    }
    // The upstream injector expects an existing script insertion point.
    if (!document.getElementsByTagName('script').length) {
      document.head.appendChild(document.createElement('script'));
    }
    ClaritySDK.init(projectId);
    if (!document.getElementById('clarity-script')) {
      throw new CapacitorException('Clarity script injection failed.', 'CLARITY_SDK_REJECTED' as ExceptionCode);
    }
    this.projectId = projectId;
  }

  async setCustomUserId(options: { customUserId: string }): Promise<void> {
    const id = text(options?.customUserId, 'customUserId');
    this.requireInitialized();
    ClaritySDK.identify(id, this.customSessionId);
    this.customUserId = id;
  }

  async setCustomSessionId(options: { customSessionId: string }): Promise<void> {
    const id = text(options?.customSessionId, 'customSessionId');
    this.requireInitialized();
    // identify requires a user ID. Keep the same anonymous ID for this page.
    const userId = this.customUserId ?? anonymousId();
    ClaritySDK.identify(userId, id);
    this.customUserId = userId;
    this.customSessionId = id;
  }

  async setCustomTag(options: { key: string; value: string | string[] }): Promise<void> {
    const key = text(options?.key, 'key');
    const value = tagValues(options?.value);
    this.requireInitialized();
    ClaritySDK.setTag(key, value);
  }

  async sendCustomEvent(options: { name: string }): Promise<void> {
    const name = text(options?.name, 'name', 254);
    this.requireInitialized();
    ClaritySDK.event(name);
  }

  async setCurrentScreenName(options: { name: string | null }): Promise<void> {
    const name = options?.name === null ? '' : text(options?.name, 'name');
    this.requireInitialized();
    ClaritySDK.setTag('screen', name);
  }

  async consent(options: { analyticsStorage: boolean; adsStorage?: boolean }): Promise<void> {
    const analytics = boolean(options?.analyticsStorage, 'analyticsStorage');
    const ads = options?.adsStorage === undefined ? false : boolean(options.adsStorage, 'adsStorage');
    this.requireInitialized();
    ClaritySDK.consentV2({
      ad_Storage: ads ? 'granted' : 'denied',
      analytics_Storage: analytics ? 'granted' : 'denied',
    });
  }

  async pause(): Promise<void> {
    throw this.unavailable('pause is available on native platforms only.');
  }
  async resume(): Promise<void> {
    throw this.unavailable('resume is available on native platforms only.');
  }
  async isPaused(): Promise<{ paused: boolean }> {
    throw this.unavailable('isPaused is available on native platforms only.');
  }
  async startNewSession(): Promise<{ sessionId: string }> {
    throw this.unavailable('startNewSession is available on native platforms only.');
  }
  async getCurrentSessionUrl(): Promise<{ url: string | null }> {
    throw this.unavailable('getCurrentSessionUrl is available on native platforms only.');
  }
  async addListener(_eventName: string, _listenerFunc: ListenerCallback): Promise<PluginListenerHandle> {
    void _eventName;
    void _listenerFunc;
    throw this.unavailable('sessionStarted is available on native platforms only.');
  }

  private requireInitialized(): void {
    if (!this.projectId) throw new CapacitorException('Call initialize first.', 'NOT_INITIALIZED' as ExceptionCode);
  }
}
