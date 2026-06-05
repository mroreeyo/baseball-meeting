import { describe, expect, it, vi } from 'vitest';
import { createChatStompClient, registerStompSubscription } from './websocketClient';
import { logout } from '../lib/auth/logout';
import { tokenStorage } from '../lib/auth/tokenStorage';

describe('websocketClient', () => {
  it('does not create a STOMP connection without an access token', () => {
    expect(() => createChatStompClient()).toThrow('accessToken');
  });

  it('uses VITE_WS_URL and sends the bearer token in STOMP CONNECT headers', () => {
    tokenStorage.setAccessToken('access-token');

    const client = createChatStompClient();

    expect(client.brokerURL).toBe('ws://localhost:8080/ws-chat');
    expect(client.connectHeaders.Authorization).toBe('Bearer access-token');
  });

  it('shared logout unsubscribes subscriptions, deactivates active clients, and clears tokens', async () => {
    tokenStorage.setAuthTokens('access-token', 'refresh-token');
    const client = createChatStompClient();
    const deactivate = vi.spyOn(client, 'deactivate').mockResolvedValue(undefined);
    const unsubscribe = vi.fn();
    registerStompSubscription({ id: 'sub-1', unsubscribe });

    await logout();

    expect(unsubscribe).toHaveBeenCalledOnce();
    expect(deactivate).toHaveBeenCalledWith({ force: true });
    expect(tokenStorage.getAccessToken()).toBeNull();
    expect(tokenStorage.getRefreshToken()).toBeNull();
  });
});
