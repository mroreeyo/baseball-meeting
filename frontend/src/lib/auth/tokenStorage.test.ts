import { describe, expect, it } from 'vitest';
import { tokenStorage } from './tokenStorage';

describe('tokenStorage', () => {
  it('stores access and refresh tokens', () => {
    tokenStorage.setAuthTokens('access-token', 'refresh-token');

    expect(tokenStorage.getAccessToken()).toBe('access-token');
    expect(tokenStorage.getRefreshToken()).toBe('refresh-token');
  });

  it('clears access, refresh, and legacy tokens', () => {
    tokenStorage.setAuthTokens('access-token', 'refresh-token');
    localStorage.setItem('jwt', 'legacy-jwt');
    localStorage.setItem('jwtToken', 'legacy-jwt-token');
    localStorage.setItem('token', 'legacy-token');

    tokenStorage.clearAuthTokens();

    expect(localStorage.getItem('accessToken')).toBeNull();
    expect(localStorage.getItem('refreshToken')).toBeNull();
    expect(localStorage.getItem('jwt')).toBeNull();
    expect(localStorage.getItem('jwtToken')).toBeNull();
    expect(localStorage.getItem('token')).toBeNull();
  });
});
