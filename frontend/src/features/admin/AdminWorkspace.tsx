import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function AdminLayout() {
  return (
    <RoleWorkspaceLayout
      title="Quản trị (ADMIN)"
      accentClass="bg-indigo-100 text-indigo-800"
      logoutRedirectPath="/admin/login"
      navItems={[
        { to: '/admin', label: 'Tổng quan & Báo cáo', end: true },
        { to: '/admin/users', label: 'Tài khoản & Vai trò' },
        { to: '/admin/inventory', label: 'Kho & Nguyên liệu' },
        { to: '/admin/audit', label: 'Nhật ký thao tác' },
      ]}
    />
  );
}

// TODO(admin): Implement admin dashboards for users, menu CRUD, inventory, vouchers, reports, and audit logs, xem docs/module-checklist.md
export function AdminPlaceholderPage({ section }: { section: string }) {
  return (
    <ModulePlaceholderPage
      title={`Quản trị — ${section}`}
      moduleName="user / inventory / promotion / report / audit"
      owner="Thành viên 1, 2 & 5"
      description="Khu vực quản trị tài khoản, thực đơn, kho nguyên liệu, mã giảm giá, doanh thu, dự báo nguyên liệu và nhật ký thao tác."
    />
  );
}
