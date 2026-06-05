import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { AuthProvider } from '../lib/auth/AuthContext';
import { tokenStorage } from '../lib/auth/tokenStorage';
import { ProtectedRoute } from './ProtectedRoute';

function renderProtectedRoute(initialPath = '/app') {
  return render(
    <MemoryRouter initialEntries={[initialPath]}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<div>Login page</div>} />
          <Route element={<ProtectedRoute />}>
            <Route path="/app" element={<div>Protected page</div>} />
          </Route>
        </Routes>
      </AuthProvider>
    </MemoryRouter>,
  );
}

describe('ProtectedRoute', () => {
  it('redirects unauthenticated users to login', () => {
    renderProtectedRoute();

    expect(screen.getByText('Login page')).toBeInTheDocument();
    expect(screen.queryByText('Protected page')).not.toBeInTheDocument();
  });

  it('renders protected content for authenticated users', () => {
    tokenStorage.setAccessToken('access-token');

    renderProtectedRoute();

    expect(screen.getByText('Protected page')).toBeInTheDocument();
  });
});
