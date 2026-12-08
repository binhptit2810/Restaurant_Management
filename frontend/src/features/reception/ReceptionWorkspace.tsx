import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function ReceptionLayout() {
  return (
    <RoleWorkspaceLayout
      title="Lễ tân (RECEPTIONIST)"
      accentClass="bg-emerald-100 text-emerald-800"
      logoutRedirectPath="/reception/login"
      navItems={[
        { to: '/reception/tables', label: 'Sơ đồ bàn' },
        { to: '/reception/reservations', label: 'Đặt bàn trước' },
        { to: '/reception/online-orders', label: 'Đơn online & Phân công' },
      ]}
    />
  );
}

// TODO(table): Implement reservation approval, online order confirmation, and nearest-driver assignment UI, xem docs/module-checklist.md
export function ReceptionPlaceholderPage({ section }: { section: string }) {
  return (
    <ModulePlaceholderPage
      title={`Lễ tân — ${section}`}
      moduleName="table / order / delivery"
      owner="Thành viên 1, 2 & 6"
      description="Xác nhận đặt bàn trước, xác nhận đơn online đến lấy/giao hàng và phân công nhân viên giao hàng gần nhất."
    />
  );
}
