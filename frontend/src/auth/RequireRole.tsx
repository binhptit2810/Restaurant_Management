import { Link, Navigate, Outlet, useLocation } from 'react-router-dom';
import type { RoleCode } from './types';
import { useAuth } from './useAuth';

interface RequireRoleProps {
  allowedRoles?: RoleCode[];
  loginPath?: string;
}

export function RequireRole({ allowedRoles, loginPath = '/login' }: RequireRoleProps) {
  const { isAuthenticated, isBootstrapping, hasAnyRole } = useAuth();
  const location = useLocation();

  if (isBootstrapping) {
    return (
      <div className="flex min-h-[40vh] items-center justify-center text-sm text-slate-500">
        Đang kiểm tra phiên đăng nhập...
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to={loginPath} state={{ from: location.pathname }} replace />;
  }

  if (allowedRoles && allowedRoles.length > 0 && !hasAnyRole(allowedRoles)) {
    return (
      <div className="mx-auto max-w-lg py-16 text-center">
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-8">
          <p className="text-sm font-semibold uppercase tracking-wide text-rose-600">403 Forbidden</p>
          <h1 className="mt-2 text-2xl font-bold text-slate-900">Không có quyền truy cập</h1>
          <p className="mt-2 text-sm text-slate-600">
            Tài khoản hiện tại không có vai trò phù hợp để mở khu vực này.
          </p>
          <div className="mt-5 flex justify-center gap-3 text-sm">
            <Link
              to="/"
              className="rounded-lg border border-slate-300 bg-white px-4 py-2 font-medium text-slate-700 hover:bg-slate-100"
            >
              Về trang chủ
            </Link>
            <Link
              to={loginPath}
              className="rounded-lg bg-slate-900 px-4 py-2 font-medium text-white hover:bg-slate-800"
            >
              Đăng nhập cổng này
            </Link>
          </div>
        </div>
      </div>
    );
  }

  return <Outlet />;
}
