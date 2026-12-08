import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function KitchenLayout() {
  return (
    <RoleWorkspaceLayout
      title="Bếp (CHEF)"
      accentClass="bg-orange-100 text-orange-800"
      logoutRedirectPath="/kitchen/login"
      navItems={[
        { to: '/kitchen', label: 'Hàng đợi phiếu món', end: true },
        { to: '/kitchen/out-of-stock', label: 'Báo món hết' },
      ]}
    />
  );
}

// TODO(kitchen): Implement real-time KDS queue via STOMP /topic/kitchen with priority by pickupTime, xem docs/module-checklist.md
export function KitchenPlaceholderPage() {
  return (
    <ModulePlaceholderPage
      title="Màn hình hàng đợi bếp (KDS)"
      moduleName="kitchen / notification"
      owner="Thành viên 3"
      description="Nhận phiếu món theo thời gian thực qua WebSocket STOMP (/topic/kitchen), ưu tiên đơn sắp đến giờ lấy và cập nhật trạng thái chế biến."
    />
  );
}
