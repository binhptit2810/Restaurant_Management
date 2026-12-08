import { ModulePlaceholderPage } from '../../shared/components/ModulePlaceholderPage';
import { RoleWorkspaceLayout } from '../../shared/layouts/RoleWorkspaceLayout';

export function CashierLayout() {
  return (
    <RoleWorkspaceLayout
      title="Thu ngân (CASHIER)"
      accentClass="bg-violet-100 text-violet-800"
      logoutRedirectPath="/cashier/login"
      navItems={[
        { to: '/cashier', label: 'Hóa đơn & VietQR', end: true },
        { to: '/cashier/shifts', label: 'Mở ca & Chốt ca' },
      ]}
    />
  );
}

// TODO(payment): Implement invoice billing, VietQR generation with Idempotency-Key, COD reconciliation, refunds, and shifts, xem docs/module-checklist.md
export function CashierPlaceholderPage() {
  return (
    <ModulePlaceholderPage
      title="Quầy thu ngân & Đối soát ca"
      moduleName="payment"
      owner="Thành viên 4"
      description="Lập hóa đơn, gộp lượt gọi tại bàn, tạo VietQR chống trùng bằng Idempotency-Key, xác nhận thanh toán, hoàn tiền và chốt ca."
    />
  );
}
