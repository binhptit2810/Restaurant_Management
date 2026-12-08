import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../../auth/useAuth';

export interface WorkspaceNavItem {
  to: string;
  label: string;
  end?: boolean;
}

interface RoleWorkspaceLayoutProps {
  title: string;
  accentClass: string;
  navItems: WorkspaceNavItem[];
  logoutRedirectPath: string;
}

export function RoleWorkspaceLayout({
  title,
  accentClass,
  navItems,
  logoutRedirectPath,
}: RoleWorkspaceLayoutProps) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate(logoutRedirectPath);
  };

  return (
    <div className="flex min-h-screen bg-slate-50">
      <aside className="flex w-64 flex-col border-r border-slate-200 bg-white">
        <div className="border-b border-slate-200 px-5 py-4">
          <Link to="/" className="text-xs font-semibold uppercase tracking-wider text-slate-400">
            RestaurantHub
          </Link>
          <div className={`mt-1 inline-flex rounded-md px-2.5 py-1 text-sm font-bold ${accentClass}`}>
            {title}
          </div>
        </div>

        <nav className="flex-1 space-y-1 p-3">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) =>
                `block rounded-lg px-3 py-2 text-sm font-medium transition ${
                  isActive
                    ? 'bg-orange-50 text-orange-700'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-slate-200 p-4 text-xs text-slate-600">
          <p className="font-semibold text-slate-900">{user?.fullName}</p>
          <p className="mt-0.5 text-slate-500">{user?.roles.join(', ')}</p>
          <div className="mt-3 flex items-center gap-2">
            <Link
              to="/menu"
              className="flex-1 rounded-md border border-slate-300 px-2.5 py-1.5 text-center font-medium text-slate-700 hover:bg-slate-100"
            >
              Thực đơn
            </Link>
            <button
              type="button"
              onClick={handleLogout}
              className="flex-1 rounded-md bg-slate-900 px-2.5 py-1.5 font-medium text-white hover:bg-slate-800"
            >
              Đăng xuất
            </button>
          </div>
        </div>
      </aside>

      <div className="flex-1 p-6 lg:p-8">
        <Outlet />
      </div>
    </div>
  );
}
