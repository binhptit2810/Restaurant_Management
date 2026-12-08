import { useParams } from 'react-router-dom';
import { ModulePlaceholderPage } from '../../../shared/components/ModulePlaceholderPage';

// TODO(delivery): Implement live order tracking with Leaflet MapView, driver ETA, and stale GPS indicator (>45s), xem docs/module-checklist.md
export function OrderTrackingPage() {
  const { id } = useParams();
  return (
    <ModulePlaceholderPage
      title={`Theo dõi đơn hàng #${id ?? ''}`}
      moduleName="delivery / notification"
      owner="Thành viên 6 & 7"
      description="Theo dõi trạng thái đơn hàng theo thời gian thực, vị trí nhân viên giao hàng gần nhất trên bản đồ Leaflet và thời gian giao dự kiến (ETA)."
    />
  );
}
