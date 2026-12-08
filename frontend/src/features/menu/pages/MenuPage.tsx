import { useState } from 'react';
import { formatVND } from '../../../shared/utils/format';
import { useMenuCategories, useMenuItems } from '../hooks/useMenu';

const PAGE_SIZE = 6;

export function MenuPage() {
  const [selectedCategoryId, setSelectedCategoryId] = useState<number | undefined>(undefined);
  const [searchInput, setSearchInput] = useState('');
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState('id,asc');
  const [availableOnly, setAvailableOnly] = useState(true);
  const [page, setPage] = useState(0);

  const categoriesQuery = useMenuCategories();
  const itemsQuery = useMenuItems({
    categoryId: selectedCategoryId,
    available: availableOnly ? true : undefined,
    q: query || undefined,
    page,
    size: PAGE_SIZE,
    sort,
  });

  const handleSearchSubmit = (event: React.FormEvent) => {
    event.preventDefault();
    setPage(0);
    setQuery(searchInput.trim());
  };

  const handleCategoryChange = (categoryId?: number) => {
    setSelectedCategoryId(categoryId);
    setPage(0);
  };

  const data = itemsQuery.data;

  return (
    <div className="space-y-6">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Thực đơn RestaurantHub</h1>
          <p className="mt-1 text-sm text-slate-500">
            Hỗ trợ tìm kiếm tiếng Việt không dấu (ví dụ: nhập &ldquo;ga&rdquo; để tìm các món Gà).
          </p>
        </div>

        <form onSubmit={handleSearchSubmit} className="flex w-full max-w-md gap-2">
          <input
            type="search"
            value={searchInput}
            onChange={(e) => setSearchInput(e.target.value)}
            placeholder="Tìm món ăn..."
            aria-label="Tìm món ăn"
            className="flex-1 rounded-xl border border-slate-300 bg-white px-3.5 py-2 text-sm focus:border-orange-500 focus:outline-none"
          />
          <button
            type="submit"
            className="rounded-xl bg-orange-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-orange-700"
          >
            Tìm kiếm
          </button>
        </form>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-slate-200 bg-white p-4">
        <div className="flex flex-wrap gap-2">
          <button
            type="button"
            onClick={() => handleCategoryChange(undefined)}
            className={`rounded-full px-3.5 py-1.5 text-sm font-medium transition ${
              selectedCategoryId === undefined
                ? 'bg-orange-600 text-white'
                : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
            }`}
          >
            Tất cả
          </button>
          {categoriesQuery.data?.map((cat) => (
            <button
              key={cat.id}
              type="button"
              onClick={() => handleCategoryChange(cat.id)}
              className={`rounded-full px-3.5 py-1.5 text-sm font-medium transition ${
                selectedCategoryId === cat.id
                  ? 'bg-orange-600 text-white'
                  : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
              }`}
            >
              {cat.name}
            </button>
          ))}
        </div>

        <div className="flex flex-wrap items-center gap-4 text-sm">
          <label className="flex items-center gap-2 text-slate-600">
            <input
              type="checkbox"
              checked={availableOnly}
              onChange={(e) => {
                setAvailableOnly(e.target.checked);
                setPage(0);
              }}
              className="rounded border-slate-300 text-orange-600"
            />
            Chỉ món còn bán
          </label>

          <select
            value={sort}
            onChange={(e) => {
              setSort(e.target.value);
              setPage(0);
            }}
            aria-label="Sắp xếp thực đơn"
            className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-700"
          >
            <option value="id,asc">Mặc định</option>
            <option value="price,asc">Giá tăng dần</option>
            <option value="price,desc">Giá giảm dần</option>
            <option value="name,asc">Tên A-Z</option>
          </select>
        </div>
      </div>

      {itemsQuery.isLoading && (
        <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center text-sm text-slate-500">
          Đang tải thực đơn...
        </div>
      )}

      {itemsQuery.isError && (
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
          Không thể tải thực đơn. Vui lòng kiểm tra backend đang chạy tại cổng 8080.
        </div>
      )}

      {data && data.content.length === 0 && (
        <div className="rounded-2xl border border-slate-200 bg-white p-10 text-center text-sm text-slate-500">
          Không tìm thấy món ăn phù hợp với bộ lọc hiện tại.
        </div>
      )}

      {data && data.content.length > 0 && (
        <>
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
            {data.content.map((item) => (
              <article
                key={item.id}
                className="flex flex-col overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs transition hover:shadow-md"
              >
                <img
                  src={item.imageUrl ?? '/images/menu/placeholder-ga.svg'}
                  alt={item.name}
                  className="h-44 w-full object-cover"
                />
                <div className="flex flex-1 flex-col p-4">
                  <div className="flex items-start justify-between gap-2">
                    <span className="rounded-md bg-orange-50 px-2 py-0.5 text-xs font-medium text-orange-700">
                      {item.categoryName}
                    </span>
                    <span
                      className={`text-xs font-medium ${
                        item.available ? 'text-emerald-600' : 'text-rose-600'
                      }`}
                    >
                      {item.available ? 'Còn bán' : 'Tạm hết'}
                    </span>
                  </div>
                  <h2 className="mt-2 text-base font-bold text-slate-900">{item.name}</h2>
                  {item.description && (
                    <p className="mt-1 line-clamp-2 flex-1 text-sm text-slate-500">
                      {item.description}
                    </p>
                  )}
                  <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
                    <span className="text-base font-extrabold text-orange-600">
                      {formatVND(item.price)}
                    </span>
                    {/* TODO(order): Wire Add to Cart and food pairing suggestions (feature 6.12), xem docs/module-checklist.md */}
                    <span className="text-xs text-slate-400">
                      {item.spicyLevel > 0 ? `Độ cay: ${item.spicyLevel}/3` : 'Không cay'}
                    </span>
                  </div>
                </div>
              </article>
            ))}
          </div>

          <div className="flex items-center justify-between rounded-xl border border-slate-200 bg-white px-4 py-3 text-sm">
            <span className="text-slate-600">
              Hiển thị trang <strong>{data.page + 1}</strong> /{' '}
              <strong>{Math.max(1, data.totalPages)}</strong> ({data.totalElements} món)
            </span>
            <div className="flex gap-2">
              <button
                type="button"
                disabled={data.first}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="rounded-lg border border-slate-300 px-3 py-1.5 font-medium text-slate-700 disabled:cursor-not-allowed disabled:opacity-40"
              >
                Trang trước
              </button>
              <button
                type="button"
                disabled={data.last}
                onClick={() => setPage((p) => p + 1)}
                className="rounded-lg border border-slate-300 px-3 py-1.5 font-medium text-slate-700 disabled:cursor-not-allowed disabled:opacity-40"
              >
                Trang sau
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
