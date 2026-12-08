import { Navigate, Route, Routes } from 'react-router-dom';
import { RequireRole } from '../auth/RequireRole';
import { AdminLayout, AdminPlaceholderPage } from '../features/admin/AdminWorkspace';
import { AdminUsersPage } from '../features/admin/pages/AdminUsersPage';
import { LoginPage } from '../features/auth/pages/LoginPage';
import { RegisterPage } from '../features/auth/pages/RegisterPage';
import { CashierLayout, CashierPlaceholderPage } from '../features/cashier/CashierWorkspace';
import { CustomerOrdersPage } from '../features/customer/pages/CustomerOrdersPage';
import { OrderTrackingPage } from '../features/customer/pages/OrderTrackingPage';
import { DriverLayout, DriverPlaceholderPage } from '../features/driver/DriverWorkspace';
import { HomePage } from '../features/home/pages/HomePage';
import { KitchenLayout, KitchenPlaceholderPage } from '../features/kitchen/KitchenWorkspace';
import { MenuPage } from '../features/menu/pages/MenuPage';
import {
  ReceptionLayout,
  ReceptionPlaceholderPage,
} from '../features/reception/ReceptionWorkspace';
import { ReceptionTablesPage } from '../features/reception/pages/ReceptionTablesPage';
import { WaiterLayout, WaiterPlaceholderPage } from '../features/waiter/WaiterWorkspace';
import { PublicLayout } from '../shared/layouts/PublicLayout';

export function AppRouter() {
  return (
    <Routes>
      {/* Public and Customer routes (only CUSTOMER has /register) */}
      <Route element={<PublicLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/menu" element={<MenuPage />} />
        <Route path="/login" element={<LoginPage role="CUSTOMER" />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route element={<RequireRole allowedRoles={['CUSTOMER']} loginPath="/login" />}>
          <Route path="/account/orders" element={<CustomerOrdersPage />} />
          <Route path="/orders/:id/track" element={<OrderTrackingPage />} />
        </Route>
      </Route>

      {/* Dedicated login portals for each of the 6 staff roles (no self-registration) */}
      <Route path="/admin/login" element={<LoginPage role="ADMIN" />} />
      <Route path="/reception/login" element={<LoginPage role="RECEPTIONIST" />} />
      <Route path="/kitchen/login" element={<LoginPage role="CHEF" />} />
      <Route path="/waiter/login" element={<LoginPage role="WAITER" />} />
      <Route path="/cashier/login" element={<LoginPage role="CASHIER" />} />
      <Route path="/driver/login" element={<LoginPage role="DELIVERY_DRIVER" />} />

      {/* Role-based workspaces */}
      <Route element={<RequireRole allowedRoles={['ADMIN']} loginPath="/admin/login" />}>
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<AdminPlaceholderPage section="Tổng quan & Báo cáo" />} />
          <Route path="users" element={<AdminUsersPage />} />
          <Route path="inventory" element={<AdminPlaceholderPage section="Kho & Nguyên liệu" />} />
          <Route path="audit" element={<AdminPlaceholderPage section="Nhật ký thao tác" />} />
          <Route path="*" element={<AdminPlaceholderPage section="Quản trị" />} />
        </Route>
      </Route>

      <Route
        element={
          <RequireRole allowedRoles={['ADMIN', 'RECEPTIONIST']} loginPath="/reception/login" />
        }
      >
        <Route path="/reception" element={<ReceptionLayout />}>
          <Route index element={<Navigate to="/reception/tables" replace />} />
          <Route path="tables" element={<ReceptionTablesPage />} />
          <Route
            path="reservations"
            element={<ReceptionPlaceholderPage section="Đặt bàn trước" />}
          />
          <Route
            path="online-orders"
            element={<ReceptionPlaceholderPage section="Đơn online & Phân công" />}
          />
          <Route path="*" element={<ReceptionPlaceholderPage section="Lễ tân" />} />
        </Route>
      </Route>

      <Route element={<RequireRole allowedRoles={['ADMIN', 'CHEF']} loginPath="/kitchen/login" />}>
        <Route path="/kitchen" element={<KitchenLayout />}>
          <Route index element={<KitchenPlaceholderPage />} />
          <Route path="*" element={<KitchenPlaceholderPage />} />
        </Route>
      </Route>

      <Route element={<RequireRole allowedRoles={['ADMIN', 'WAITER']} loginPath="/waiter/login" />}>
        <Route path="/waiter" element={<WaiterLayout />}>
          <Route index element={<WaiterPlaceholderPage />} />
          <Route path="*" element={<WaiterPlaceholderPage />} />
        </Route>
      </Route>

      <Route
        element={<RequireRole allowedRoles={['ADMIN', 'CASHIER']} loginPath="/cashier/login" />}
      >
        <Route path="/cashier" element={<CashierLayout />}>
          <Route index element={<CashierPlaceholderPage />} />
          <Route path="*" element={<CashierPlaceholderPage />} />
        </Route>
      </Route>

      <Route
        element={
          <RequireRole allowedRoles={['ADMIN', 'DELIVERY_DRIVER']} loginPath="/driver/login" />
        }
      >
        <Route path="/driver" element={<DriverLayout />}>
          <Route index element={<DriverPlaceholderPage />} />
          <Route path="*" element={<DriverPlaceholderPage />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
