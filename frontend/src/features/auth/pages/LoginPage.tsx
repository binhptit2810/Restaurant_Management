import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { z } from 'zod';
import { ROLE_PORTALS, STAFF_ROLES } from '../../../auth/rolePortals';
import type { ProblemDetailError, RoleCode } from '../../../auth/types';
import { useAuth } from '../../../auth/useAuth';

const loginSchema = z.object({
  username: z.string().trim().min(1, 'Vui lòng nhập tên đăng nhập'),
  password: z.string().min(1, 'Vui lòng nhập mật khẩu'),
});

type LoginFormValues = z.infer<typeof loginSchema>;

interface LoginPageProps {
  role?: RoleCode;
}

export function LoginPage({ role = 'CUSTOMER' }: LoginPageProps) {
  const portal = ROLE_PORTALS[role];
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [serverError, setServerError] = useState<string | null>(null);

  const fromPath = (location.state as { from?: string } | null)?.from;

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (values: LoginFormValues) => {
    setServerError(null);
    try {
      await login({
        username: values.username,
        password: values.password,
        expectedRole: role,
      });
      navigate(fromPath || portal.homePath, { replace: true });
    } catch (error) {
      if (axios.isAxiosError<ProblemDetailError>(error)) {
        const problem = error.response?.data;
        if (error.response?.status === 403 || problem?.errorCode === 'ACCESS_DENIED') {
          setServerError(
            `Tài khoản này không có vai trò ${portal.label} (${role}) để đăng nhập tại cổng này.`,
          );
        } else {
          setServerError(problem?.detail || 'Đăng nhập thất bại. Vui lòng kiểm tra thông tin.');
        }
      } else {
        setServerError('Không thể kết nối máy chủ.');
      }
    }
  };

  return (
    <div className="flex min-h-[75vh] items-center justify-center px-4 py-10">
      <div className="w-full max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-xs">
        <div className="flex items-center justify-between gap-2">
          <span className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${portal.badgeClass}`}>
            Cổng {portal.label} ({role})
          </span>
          <Link to="/" className="text-xs font-medium text-slate-500 hover:text-slate-800">
            ← Trang chủ
          </Link>
        </div>

        <h1 className="mt-4 text-2xl font-bold text-slate-900">Đăng nhập {portal.label}</h1>
        <p className="mt-1 text-sm text-slate-500">{portal.description}</p>

        {serverError && (
          <div
            role="alert"
            className="mt-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700"
          >
            {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4">
          <div>
            <label htmlFor="username" className="block text-sm font-medium text-slate-700">
              Tên đăng nhập
            </label>
            <input
              id="username"
              type="text"
              autoComplete="username"
              {...register('username')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-orange-500 focus:outline-none"
            />
            {errors.username && (
              <p className="mt-1 text-xs text-rose-600">{errors.username.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="password" className="block text-sm font-medium text-slate-700">
              Mật khẩu
            </label>
            <input
              id="password"
              type="password"
              autoComplete="current-password"
              {...register('password')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-orange-500 focus:outline-none"
            />
            {errors.password && (
              <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>
            )}
          </div>

          <button
            type="submit"
            disabled={isSubmitting}
            className={`w-full rounded-xl px-4 py-2.5 text-sm font-semibold text-white transition disabled:opacity-50 ${portal.buttonClass}`}
          >
            {isSubmitting ? 'Đang đăng nhập...' : `Đăng nhập ${portal.label}`}
          </button>
        </form>

        {portal.allowRegistration ? (
          <p className="mt-5 text-center text-sm text-slate-500">
            Chưa có tài khoản khách hàng?{' '}
            <Link to="/register" className="font-semibold text-orange-600 hover:underline">
              Đăng ký ngay
            </Link>
          </p>
        ) : (
          <div className="mt-5 rounded-xl bg-slate-50 p-3.5 text-xs text-slate-600">
            <p className="font-medium text-slate-700">
              Tài khoản nhân viên không tự đăng ký — do Quản trị viên (ADMIN) cấp.
            </p>
            <div className="mt-2.5 flex flex-wrap gap-x-3 gap-y-1.5 border-t border-slate-200 pt-2.5">
              {STAFF_ROLES.filter((staffRole) => staffRole !== role).map((staffRole) => {
                const target = ROLE_PORTALS[staffRole];
                return (
                  <Link
                    key={staffRole}
                    to={target.loginPath}
                    className="font-medium text-slate-500 hover:text-slate-900 hover:underline"
                  >
                    {target.label}
                  </Link>
                );
              })}
              <Link
                to={ROLE_PORTALS.CUSTOMER.loginPath}
                className="font-medium text-orange-600 hover:underline"
              >
                Khách hàng
              </Link>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
