import type { RoleCode } from './types';

export interface RolePortalConfig {
  role: RoleCode;
  label: string;
  loginPath: string;
  homePath: string;
  description: string;
  badgeClass: string;
  buttonClass: string;
  allowRegistration: boolean;
}

export const ROLE_PORTALS: Record<RoleCode, RolePortalConfig> = {
  CUSTOMER: {
    role: 'CUSTOMER',
    label: 'Khách hàng',
    loginPath: '/login',
    homePath: '/menu',
    description: 'Đăng nhập để đặt bàn, đặt món và theo dõi đơn hàng của bạn.',
    badgeClass: 'bg-orange-100 text-orange-800',
    buttonClass: 'bg-orange-600 hover:bg-orange-700',
    allowRegistration: true,
  },
  ADMIN: {
    role: 'ADMIN',
    label: 'Quản trị viên',
    loginPath: '/admin/login',
    homePath: '/admin/users',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Quản trị viên (ADMIN).',
    badgeClass: 'bg-indigo-100 text-indigo-800',
    buttonClass: 'bg-indigo-600 hover:bg-indigo-700',
    allowRegistration: false,
  },
  RECEPTIONIST: {
    role: 'RECEPTIONIST',
    label: 'Lễ tân',
    loginPath: '/reception/login',
    homePath: '/reception/tables',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Lễ tân (RECEPTIONIST).',
    badgeClass: 'bg-emerald-100 text-emerald-800',
    buttonClass: 'bg-emerald-600 hover:bg-emerald-700',
    allowRegistration: false,
  },
  CHEF: {
    role: 'CHEF',
    label: 'Đầu bếp',
    loginPath: '/kitchen/login',
    homePath: '/kitchen',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Đầu bếp (CHEF).',
    badgeClass: 'bg-amber-100 text-amber-800',
    buttonClass: 'bg-amber-600 hover:bg-amber-700',
    allowRegistration: false,
  },
  WAITER: {
    role: 'WAITER',
    label: 'Phục vụ',
    loginPath: '/waiter/login',
    homePath: '/waiter',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Nhân viên phục vụ (WAITER).',
    badgeClass: 'bg-sky-100 text-sky-800',
    buttonClass: 'bg-sky-600 hover:bg-sky-700',
    allowRegistration: false,
  },
  CASHIER: {
    role: 'CASHIER',
    label: 'Thu ngân',
    loginPath: '/cashier/login',
    homePath: '/cashier',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Thu ngân (CASHIER).',
    badgeClass: 'bg-violet-100 text-violet-800',
    buttonClass: 'bg-violet-600 hover:bg-violet-700',
    allowRegistration: false,
  },
  DELIVERY_DRIVER: {
    role: 'DELIVERY_DRIVER',
    label: 'Nhân viên giao hàng',
    loginPath: '/driver/login',
    homePath: '/driver',
    description: 'Cổng đăng nhập nội bộ dành riêng cho Nhân viên giao hàng (DELIVERY_DRIVER).',
    badgeClass: 'bg-teal-100 text-teal-800',
    buttonClass: 'bg-teal-600 hover:bg-teal-700',
    allowRegistration: false,
  },
};

export const STAFF_ROLES: RoleCode[] = [
  'RECEPTIONIST',
  'CHEF',
  'WAITER',
  'CASHIER',
  'DELIVERY_DRIVER',
  'ADMIN',
];

export function getPrimaryPortalForRoles(roles: RoleCode[]): RolePortalConfig {
  if (roles.includes('ADMIN')) return ROLE_PORTALS.ADMIN;
  if (roles.includes('RECEPTIONIST')) return ROLE_PORTALS.RECEPTIONIST;
  if (roles.includes('CHEF')) return ROLE_PORTALS.CHEF;
  if (roles.includes('WAITER')) return ROLE_PORTALS.WAITER;
  if (roles.includes('CASHIER')) return ROLE_PORTALS.CASHIER;
  if (roles.includes('DELIVERY_DRIVER')) return ROLE_PORTALS.DELIVERY_DRIVER;
  return ROLE_PORTALS.CUSTOMER;
}
