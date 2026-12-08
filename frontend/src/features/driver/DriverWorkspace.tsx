import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function DriverLayout() {
  return (
    <RoleWorkspaceLayout
      title="Giao hàng (DRIVER)"
      accentClass="bg-teal-100 text-teal-800"
      logoutRedirectPath="/driver/login"
      navItems={[
        { to: '/driver', label: 'Đơn được phân công', end: true },
        { to: '/driver/cod', label: 'Tiền thu hộ (COD)' },
      ]}
    />
  );
}

// TODO(delivery): Implement driver mobile workflow with Geolocation API, offline GPS queue (500 points), and COD confirmation, xem docs/module-checklist.md
export function DriverPlaceholderPage() {
  return (
    <ModulePlaceholderPage
      title="Ứng dụng nhân viên giao hàng"
      moduleName="delivery"
      owner="Thành viên 6"
      description="Nhận đơn giao, bật chia sẻ GPS khi đang giao, lưu tạm tọa độ khi mất mạng và tự động gửi lại theo thứ tự recordedAt khi có mạng."
    />
  );
}
