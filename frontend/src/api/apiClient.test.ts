import { AxiosHeaders, type AxiosAdapter } from 'axios';
import { describe, expect, it, vi } from 'vitest';
import { apiClient } from './apiClient';
import { tokenStorage } from '../lib/auth/tokenStorage';

describe('apiClient', () => {
  it('attaches the bearer token from tokenStorage', async () => {
    tokenStorage.setAccessToken('access-token');
    const adapter = vi.fn<AxiosAdapter>().mockResolvedValue({
      data: { ok: true },
      status: 200,
      statusText: 'OK',
      headers: {},
      config: { headers: new AxiosHeaders() },
    });

    await apiClient.get('/me', { adapter });

    expect(adapter).toHaveBeenCalledOnce();
    expect(adapter.mock.calls[0][0].headers.Authorization).toBe('Bearer access-token');
  });

  it('clears auth state/storage and notifies UI on 401 responses', async () => {
    tokenStorage.setAuthTokens('access-token', 'refresh-token');
    localStorage.setItem('jwt', 'legacy-token');
    const unauthorizedListener = vi.fn();
    const logoutListener = vi.fn();
    window.addEventListener('auth:unauthorized', unauthorizedListener);
    window.addEventListener('auth:logout', logoutListener);

    const adapter: AxiosAdapter = (config) =>
      Promise.reject({
        config,
        response: { status: 401 },
      });

    await expect(apiClient.get('/private', { adapter })).rejects.toMatchObject({
      response: { status: 401 },
    });

    expect(tokenStorage.getAccessToken()).toBeNull();
    expect(tokenStorage.getRefreshToken()).toBeNull();
    expect(localStorage.getItem('jwt')).toBeNull();
    expect(logoutListener).toHaveBeenCalledOnce();
    expect(unauthorizedListener).toHaveBeenCalledOnce();

    window.removeEventListener('auth:unauthorized', unauthorizedListener);
    window.removeEventListener('auth:logout', logoutListener);
  });
});
