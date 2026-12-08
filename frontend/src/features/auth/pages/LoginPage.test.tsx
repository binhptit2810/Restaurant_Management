import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { authApi } from '../../../api/authApi';
import { AuthProvider } from '../../../auth/AuthProvider';
import { LoginPage } from './LoginPage';

describe('Role-specific LoginPage portals', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('shows register link only on CUSTOMER login portal and sends expectedRole=CUSTOMER', async () => {
    const loginSpy = vi.spyOn(authApi, 'login').mockResolvedValue({
      accessToken: 'cust-token',
      tokenType: 'Bearer',
      expiresInSeconds: 900,
      user: {
        id: 7,
        username: 'customer',
        fullName: 'Khách hàng mẫu',
        phone: null,
        email: null,
        roles: ['CUSTOMER'],
      },
    });

    render(
      <MemoryRouter initialEntries={['/login']}>
        <AuthProvider skipInitialRefresh>
          <LoginPage role="CUSTOMER" />
        </AuthProvider>
      </MemoryRouter>,
    );

    expect(screen.getByRole('link', { name: 'Đăng ký ngay' })).toHaveAttribute('href', '/register');

    await userEvent.type(screen.getByLabelText('Tên đăng nhập'), 'customer');
    await userEvent.type(screen.getByLabelText('Mật khẩu'), 'Pass1234');
    await userEvent.click(screen.getByRole('button', { name: 'Đăng nhập Khách hàng' }));

    await waitFor(() => {
      expect(loginSpy).toHaveBeenCalledWith({
        username: 'customer',
        password: 'Pass1234',
        expectedRole: 'CUSTOMER',
      });
    });
  });

  it('hides register link on staff login portals (e.g. CHEF) and sends expectedRole=CHEF', async () => {
    const loginSpy = vi.spyOn(authApi, 'login').mockResolvedValue({
      accessToken: 'chef-token',
      tokenType: 'Bearer',
      expiresInSeconds: 900,
      user: {
        id: 3,
        username: 'chef',
        fullName: 'Bếp trưởng',
        phone: null,
        email: null,
        roles: ['CHEF'],
      },
    });

    render(
      <MemoryRouter initialEntries={['/kitchen/login']}>
        <AuthProvider skipInitialRefresh>
          <LoginPage role="CHEF" />
        </AuthProvider>
      </MemoryRouter>,
    );

    expect(screen.queryByRole('link', { name: /Đăng ký/i })).not.toBeInTheDocument();
    expect(screen.getByText(/do Quản trị viên \(ADMIN\) cấp/i)).toBeInTheDocument();

    await userEvent.type(screen.getByLabelText('Tên đăng nhập'), 'chef');
    await userEvent.type(screen.getByLabelText('Mật khẩu'), 'Pass1234');
    await userEvent.click(screen.getByRole('button', { name: 'Đăng nhập Đầu bếp' }));

    await waitFor(() => {
      expect(loginSpy).toHaveBeenCalledWith({
        username: 'chef',
        password: 'Pass1234',
        expectedRole: 'CHEF',
      });
    });
  });
});
