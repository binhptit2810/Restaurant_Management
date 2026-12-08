import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { getPrimaryPortalForRoles, ROLE_PORTALS, STAFF_ROLES } from '../../auth/rolePortals';
import { useAuth } from '../../auth/useAuth';

export function PublicLayout() {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    const targetLogin = user ? getPrimaryPortalForRoles(user.roles).loginPath : '/login';
    await logout();
    navigate(targetLogin);
  };

  return (
    <div className="flex min-h-screen flex-col">
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3.5">
          <Link to="/" className="flex items-center gap-2 text-lg font-bold text-orange-600">
            <span className="inline-flex h-8 w-8 items-center justify-center rounded-lg bg-orange-600 text-sm font-bold text-white">
              RH
            </span>
            <span>RestaurantHub</span>
          </Link>

          <nav className="flex items-center gap-5 text-sm font-medium text-slate-600">
            <NavLink
              to="/"
              end
              className={({ isActive }) =>
                isActive ? 'text-orange-600' : 'transition hover:text-slate-900'
              }
            >
              Trang chủ
            </NavLink>
            <NavLink
              to="/menu"
              className={({ isActive }) =>
                isActive ? 'text-orange-600' : 'transition hover:text-slate-900'
              }
            >
              Thực đơn
            </NavLink>
            {isAuthenticated && user && (
              <NavLink
                to={getPrimaryPortalForRoles(user.roles).homePath}
                className={({ isActive }) =>
                  isActive ? 'text-orange-600' : 'transition hover:text-slate-900'
                }
              >
                Khu vực làm việc
              </NavLink>
            )}
          </nav>

          <div className="flex items-center gap-3 text-sm">
            {isAuthenticated && user ? (
              <>
                <span className="hidden text-slate-600 sm:inline">
                  Xin chào, <strong className="text-slate-900">{user.fullName}</strong> (
                  {user.roles.join(', ')})
                </span>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="rounded-lg border border-slate-300 px-3 py-1.5 font-medium text-slate-700 transition hover:bg-slate-100"
                >
                  Đăng xuất
                </button>
              </>
            ) : (
              <>
                <Link
                  to="/login"
                  className="rounded-lg px-3 py-1.5 font-medium text-slate-700 transition hover:bg-slate-100"
                >
                  Đăng nhập
                </Link>
                <Link
                  to="/register"
                  className="rounded-lg bg-orange-600 px-3.5 py-1.5 font-medium text-white transition hover:bg-orange-700"
                >
                  Đăng ký khách hàng
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-8">
        <Outlet />
      </main>

      <footer className="border-t border-slate-200 bg-white py-5 text-xs text-slate-500">
        <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-3 px-4 sm:flex-row">
          <span>
            RestaurantHub — Nền tảng quản lý nhà hàng (Ăn tại bàn · Đến lấy · Giao tận nơi)
          </span>
          <div className="flex flex-wrap items-center justify-center gap-x-3 gap-y-1">
            <span className="font-medium text-slate-400">Cổng nhân viên:</span>
            {STAFF_ROLES.map((staffRole) => {
              const portal = ROLE_PORTALS[staffRole];
              return (
                <Link
                  key={staffRole}
                  to={portal.loginPath}
                  className="font-medium text-slate-600 transition hover:text-orange-600 hover:underline"
                >
                  {portal.label}
                </Link>
              );
            })}
          </div>
        </div>
      </footer>
    </div>
  );
}
