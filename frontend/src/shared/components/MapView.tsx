import { MapContainer, Marker, Popup, TileLayer } from 'react-leaflet';
import L from 'leaflet';

export interface MapMarkerItem {
  id: string;
  latitude: number;
  longitude: number;
  title: string;
  description?: string;
}

export interface MapViewProps {
  center: [number, number];
  zoom?: number;
  markers?: MapMarkerItem[];
  className?: string;
}

// Inline SVG pin so Leaflet markers never rely on broken relative PNG asset paths in Vite builds
const defaultMarkerIcon = L.divIcon({
  className: 'restauranthub-map-pin',
  html: `<div style="width:24px;height:24px;border-radius:9999px;background:#ea580c;border:3px solid #ffffff;box-shadow:0 2px 6px rgba(0,0,0,0.35);"></div>`,
  iconSize: [24, 24],
  iconAnchor: [12, 12],
  popupAnchor: [0, -14],
});

/**
 * MapView wraps Leaflet/OpenStreetMap so pages remain decoupled from the underlying map provider.
 */
export function MapView({
  center,
  zoom = 15,
  markers = [],
  className = 'h-72 w-full rounded-xl overflow-hidden border border-slate-200',
}: MapViewProps) {
  return (
    <div className={className} data-testid="map-view">
      <MapContainer center={center} zoom={zoom} scrollWheelZoom={false} className="h-full w-full">
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {markers.map((marker) => (
          <Marker
            key={marker.id}
            position={[marker.latitude, marker.longitude]}
            icon={defaultMarkerIcon}
          >
            <Popup>
              <div className="text-sm">
                <p className="font-semibold text-slate-900">{marker.title}</p>
                {marker.description && <p className="mt-1 text-slate-600">{marker.description}</p>}
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}
