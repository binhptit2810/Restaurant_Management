import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { menuApi } from '../../../api/menuApi';
import { MapView } from '../../../shared/components/MapView';

export function HomePage() {
  const { data: info, isLoading } = useQuery({
    queryKey: ['restaurant-info'],
    queryFn: () => menuApi.getRestaurantInfo(),
  });

  const center: [number, number] = info
    ? [Number(info.latitude), Number(info.longitude)]
    : [10.773412, 106.703721];

  return (
    <div className="space-y-10">
      <section className="rounded-3xl bg-gradient-to-br from-orange-600 to-amber-500 p-8 text-white shadow-sm lg:p-12">
        <p className="text-xs font-semibold uppercase tracking-widest text-orange-100">
          Ăn tại bàn · Đặt đến lấy · Giao tận nơi
        </p>
        <h1 className="mt-3 text-3xl font-extrabold tracking-tight sm:text-4xl">
          {info?.name ?? 'RestaurantHub Kitchen & Grill'}
        </h1>
        <p className="mt-3 max-w-2xl text-base text-orange-50">
          {info?.description ??
            'Đặt món nhanh chóng, theo dõi đơn hàng và giao hàng theo thời gian thực.'}
        </p>
        <div className="mt-6 flex flex-wrap gap-3">
          <Link
            to="/menu"
            className="rounded-xl bg-white px-5 py-2.5 text-sm font-semibold text-orange-700 shadow-xs transition hover:bg-orange-50"
          >
            Khám phá thực đơn
          </Link>
          <Link
            to="/login"
            className="rounded-xl border border-white/40 bg-white/10 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-white/20"
          >
            Đăng nhập khách hàng
          </Link>
        </div>
      </section>

      <section className="grid gap-6 lg:grid-cols-5">
        <div className="rounded-2xl border border-slate-200 bg-white p-6 lg:col-span-2">
          <h2 className="text-lg font-bold text-slate-900">Thông tin nhà hàng</h2>
          {isLoading ? (
            <p className="mt-4 text-sm text-slate-500">Đang tải thông tin...</p>
          ) : info ? (
            <dl className="mt-4 space-y-3 text-sm">
              <div>
                <dt className="font-medium text-slate-500">Địa chỉ</dt>
                <dd className="mt-0.5 text-slate-900">{info.address}</dd>
              </div>
              <div>
                <dt className="font-medium text-slate-500">Giờ mở cửa</dt>
                <dd className="mt-0.5 text-slate-900">{info.openingHours}</dd>
              </div>
              <div>
                <dt className="font-medium text-slate-500">Điện thoại</dt>
                <dd className="mt-0.5 text-slate-900">{info.phone}</dd>
              </div>
              {info.email && (
                <div>
                  <dt className="font-medium text-slate-500">Email</dt>
                  <dd className="mt-0.5 text-slate-900">{info.email}</dd>
                </div>
              )}
              <div className="pt-2">
                <a
                  href={`https://www.google.com/maps/search/?api=1&query=${info.latitude},${info.longitude}`}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center rounded-lg border border-orange-200 bg-orange-50 px-3.5 py-2 text-xs font-semibold text-orange-700 transition hover:bg-orange-100"
                >
                  Mở chỉ đường đến quán
                </a>
              </div>
            </dl>
          ) : (
            <p className="mt-4 text-sm text-slate-500">
              Chưa có thông tin nhà hàng (hãy chạy backend với profile dev).
            </p>
          )}
        </div>

        <div className="lg:col-span-3">
          <MapView
            center={center}
            zoom={16}
            markers={
              info
                ? [
                    {
                      id: String(info.id),
                      latitude: Number(info.latitude),
                      longitude: Number(info.longitude),
                      title: info.name,
                      description: info.address,
                    },
                  ]
                : []
            }
          />
        </div>
      </section>
    </div>
  );
}
