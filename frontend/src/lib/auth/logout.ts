import { deactivateActiveStompSessions } from '../../api/websocketClient';
import { tokenStorage } from './tokenStorage';

export type LogoutReason = 'manual' | 'unauthorized' | 'session-expired';

export interface LogoutOptions {
  reason?: LogoutReason;
  notify?: boolean;
}

export async function logout(options: LogoutOptions = {}): Promise<void> {
  const { reason = 'manual', notify = true } = options;

  await deactivateActiveStompSessions();
  tokenStorage.clearAuthTokens();

  if (!notify) {
    return;
  }

  window.dispatchEvent(new CustomEvent('auth:logout', { detail: { reason } }));
  if (reason === 'unauthorized') {
    window.dispatchEvent(new CustomEvent('auth:unauthorized'));
  }
}
