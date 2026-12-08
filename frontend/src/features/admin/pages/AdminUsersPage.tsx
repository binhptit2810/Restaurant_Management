import { zodResolver } from '@hookform/resolvers/zod';
import axios from 'axios';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { ROLE_PORTALS, STAFF_ROLES } from '../../../auth/rolePortals';
import type { ProblemDetailError } from '../../../auth/types';
import { formatDateVN } from '../../../shared/utils/format';
import { useAdminUsers, useCreateStaffUser } from '../hooks/useAdminUsers';

const staffRoleEnum = z.enum([
  'RECEPTIONIST',
  'CHEF',
  'WAITER',
  'CASHIER',
  'DELIVERY_DRIVER',
  'ADMIN',
]);

const createStaffSchema = z.object({
  username: z.string().trim().min(3, 'Tên đăng nhập tối thiểu 3 ký tự'),
  fullName: z.string().trim().min(2, 'Vui lòng nhập họ tên'),
  password: z.string().min(8, 'Mật khẩu tối thiểu 8 ký tự'),
  role: staffRoleEnum,
  phone: z.string().trim().optional(),
  email: z.string().trim().email('Email không hợp lệ').or(z.literal('')).optional(),
});

type CreateStaffFormValues = z.infer<typeof createStaffSchema>;

export function AdminUsersPage() {
  const usersQuery = useAdminUsers();
  const createMutation = useCreateStaffUser();
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<CreateStaffFormValues>({
    resolver: zodResolver(createStaffSchema),
    defaultValues: {
      role: 'RECEPTIONIST',
    },
  });

  const onSubmit = async (values: CreateStaffFormValues) => {
    setSuccessMessage(null);
    setErrorMessage(null);
    try {
      const created = await createMutation.mutateAsync({
        username: values.username,
        fullName: values.fullName,
        password: values.password,
        role: values.role,
        phone: values.phone || undefined,
        email: values.email || undefined,
      });
      const portal = ROLE_PORTALS[values.role];
      setSuccessMessage(
        `Đã tạo tài khoản "${created.username}" (${portal.label}). Cổng đăng nhập riêng: ${portal.loginPath}`,
      );
      reset({
        username: '',
        fullName: '',
        password: '',
        role: values.role,
        phone: '',
        email: '',
      });
    } catch (error) {
      if (axios.isAxiosError<ProblemDetailError>(error)) {
        setErrorMessage(error.response?.data?.detail || 'Không thể tạo tài khoản nhân viên.');
      } else {
        setErrorMessage('Không thể kết nối máy chủ.');
      }
    }
  };

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Quản lý tài khoản &amp; Cấp tài khoản nhân viên</h1>
        <p className="mt-1 text-sm text-slate-500">
          Khách hàng (<code>CUSTOMER</code>) tự đăng ký tại <code>/register</code>. Quản trị viên (
          <code>ADMIN</code>) tạo tài khoản cho 6 vai trò nhân viên tại đây; mỗi vai trò đăng nhập ở
          cổng riêng.
        </p>
      </div>

      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
        <h2 className="text-lg font-bold text-slate-900">Tạo tài khoản nhân viên mới</h2>

        {successMessage && (
          <div
            role="status"
            className="mt-4 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800"
          >
            {successMessage}
          </div>
        )}

        {errorMessage && (
          <div
            role="alert"
            className="mt-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700"
          >
            {errorMessage}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          <div>
            <label htmlFor="staff-username" className="block text-sm font-medium text-slate-700">
              Tên đăng nhập *
            </label>
            <input
              id="staff-username"
              type="text"
              {...register('username')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {errors.username && (
              <p className="mt-1 text-xs text-rose-600">{errors.username.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="staff-fullname" className="block text-sm font-medium text-slate-700">
              Họ và tên *
            </label>
            <input
              id="staff-fullname"
              type="text"
              {...register('fullName')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {errors.fullName && (
              <p className="mt-1 text-xs text-rose-600">{errors.fullName.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="staff-role" className="block text-sm font-medium text-slate-700">
              Vai trò *
            </label>
            <select
              id="staff-role"
              {...register('role')}
              className="mt-1 w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            >
              {STAFF_ROLES.map((staffRole) => {
                const portal = ROLE_PORTALS[staffRole];
                return (
                  <option key={staffRole} value={staffRole}>
                    {portal.label} ({staffRole}) — {portal.loginPath}
                  </option>
                );
              })}
            </select>
            {errors.role && <p className="mt-1 text-xs text-rose-600">{errors.role.message}</p>}
          </div>

          <div>
            <label htmlFor="staff-password" className="block text-sm font-medium text-slate-700">
              Mật khẩu *
            </label>
            <input
              id="staff-password"
              type="password"
              {...register('password')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {errors.password && (
              <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="staff-phone" className="block text-sm font-medium text-slate-700">
              Số điện thoại
            </label>
            <input
              id="staff-phone"
              type="text"
              {...register('phone')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
          </div>

          <div>
            <label htmlFor="staff-email" className="block text-sm font-medium text-slate-700">
              Email
            </label>
            <input
              id="staff-email"
              type="email"
              {...register('email')}
              className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-indigo-500 focus:outline-none"
            />
            {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
          </div>

          <div className="sm:col-span-2 lg:col-span-3">
            <button
              type="submit"
              disabled={isSubmitting || createMutation.isPending}
              className="rounded-xl bg-indigo-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:opacity-50"
            >
              {isSubmitting || createMutation.isPending ? 'Đang tạo...' : 'Tạo tài khoản nhân viên'}
            </button>
          </div>
        </form>
      </section>

      <section className="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-bold text-slate-900">Danh sách tài khoản hệ thống</h2>
          <button
            type="button"
            onClick={() => void usersQuery.refetch()}
            className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-100"
          >
            Làm mới
          </button>
        </div>

        {usersQuery.isLoading && (
          <p className="mt-4 text-sm text-slate-500">Đang tải danh sách tài khoản...</p>
        )}

        {usersQuery.isError && (
          <p className="mt-4 text-sm text-rose-600">Không thể tải danh sách tài khoản.</p>
        )}

        {usersQuery.data && (
          <div className="mt-4 overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b border-slate-200 text-xs uppercase text-slate-500">
                <tr>
                  <th className="py-2.5 pr-4">Username</th>
                  <th className="py-2.5 pr-4">Họ tên</th>
                  <th className="py-2.5 pr-4">Vai trò &amp; Cổng đăng nhập</th>
                  <th className="py-2.5 pr-4">Liên hệ</th>
                  <th className="py-2.5 pr-4">Trạng thái</th>
                  <th className="py-2.5">Ngày tạo (VN)</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {usersQuery.data.map((u) => (
                  <tr key={u.id}>
                    <td className="py-3 pr-4 font-semibold text-slate-900">{u.username}</td>
                    <td className="py-3 pr-4 text-slate-700">{u.fullName}</td>
                    <td className="py-3 pr-4">
                      <div className="flex flex-wrap gap-1.5">
                        {u.roles.map((r) => {
                          const portal = ROLE_PORTALS[r];
                          return (
                            <span
                              key={r}
                              className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold ${portal.badgeClass}`}
                            >
                              {portal.label}
                              <span className="font-normal opacity-75">({portal.loginPath})</span>
                            </span>
                          );
                        })}
                      </div>
                    </td>
                    <td className="py-3 pr-4 text-xs text-slate-500">
                      {u.email || u.phone || '—'}
                    </td>
                    <td className="py-3 pr-4">
                      <span
                        className={`rounded-full px-2 py-0.5 text-xs font-medium ${
                          u.active
                            ? 'bg-emerald-100 text-emerald-700'
                            : 'bg-slate-200 text-slate-600'
                        }`}
                      >
                        {u.active ? 'Hoạt động' : 'Đã khóa'}
                      </span>
                    </td>
                    <td className="py-3 text-xs text-slate-500">{formatDateVN(u.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
