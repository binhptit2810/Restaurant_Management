import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function WaiterLayout() {
  return (
    <RoleWorkspaceLayout
      title="Phục vụ (WAITER)"
      accentClass="bg-sky-100 text-sky-800"
      logoutRedirectPath="/waiter/login"
      navItems={[
        { to: '/waiter', label: 'Gọi món & Ra món', end: true },
        { to: '/waiter/packaging', label: 'Đóng gói & Bàn giao' },
      ]}
    />
  );
}

// TODO(kitchen): Implement dine-in order entry, READY dish alerts, online packaging, and pickup code verification, xem docs/module-checklist.md
export function WaiterPlaceholderPage() {
  return (
    <ModulePlaceholderPage
      title="Khu vực nhân viên phục vụ"
      moduleName="order / kitchen / notification"
      owner="Thành viên 3"
      description="Ghi món tại bàn, gửi xuống bếp, nhận thông báo khi món READY, đóng gói đơn online và đối chiếu mã lấy món."
    />
  );
}
