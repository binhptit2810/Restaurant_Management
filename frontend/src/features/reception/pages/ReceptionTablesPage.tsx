import { useRestaurantTables } from '../hooks/useTables';

const STATUS_BADGE: Record<string, string> = {
  AVAILABLE: 'bg-emerald-100 text-emerald-800',
  OCCUPIED: 'bg-orange-100 text-orange-800',
  RESERVED: 'bg-blue-100 text-blue-800',
  MAINTENANCE: 'bg-slate-200 text-slate-700',
};

export function ReceptionTablesPage() {
  const { data: tables, isLoading, isError, refetch } = useRestaurantTables();

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Sơ đồ bàn nhà hàng</h1>
          <p className="mt-1 text-sm text-slate-500">
            Dữ liệu trực tiếp từ <code>GET /api/restaurant-tables</code> (chỉ ADMIN và RECEPTIONIST).
          </p>
        </div>
        <button
          type="button"
          onClick={() => void refetch()}
          className="rounded-xl border border-slate-300 bg-white px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-100"
        >
          Làm mới
        </button>
      </div>

      {isLoading && (
        <div className="rounded-2xl border border-slate-200 bg-white p-8 text-sm text-slate-500">
          Đang tải danh sách bàn...
        </div>
      )}

      {isError && (
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
          Không thể tải sơ đồ bàn (kiểm tra quyền đăng nhập ADMIN/RECEPTIONIST hoặc kết nối backend).
        </div>
      )}

      {tables && (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {tables.map((table) => (
            <div
              key={table.id}
              className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs"
            >
              <div className="flex items-center justify-between">
                <span className="text-lg font-extrabold text-slate-900">{table.code}</span>
                <span
                  className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                    STATUS_BADGE[table.status] ?? 'bg-slate-100 text-slate-700'
                  }`}
                >
                  {table.status}
                </span>
              </div>
              <p className="mt-2 text-sm font-medium text-slate-700">{table.name}</p>
              <div className="mt-3 flex items-center justify-between text-xs text-slate-500">
                <span>Sức chứa: {table.capacity} khách</span>
                <span>{table.floorArea ?? 'Chung'}</span>
              </div>
              {/* TODO(table): Add open dining session and reservation actions, xem docs/module-checklist.md */}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
