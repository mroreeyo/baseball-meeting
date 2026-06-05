import '@testing-library/jest-dom/vitest';
import { afterEach, beforeEach, vi } from 'vitest';

vi.stubEnv('VITE_API_BASE_URL', 'http://localhost:8080');
vi.stubEnv('VITE_WS_URL', 'ws://localhost:8080/ws-chat');

beforeEach(() => {
  vi.stubEnv('VITE_API_BASE_URL', 'http://localhost:8080');
  vi.stubEnv('VITE_WS_URL', 'ws://localhost:8080/ws-chat');
  localStorage.clear();
});

afterEach(() => {
  localStorage.clear();
});
