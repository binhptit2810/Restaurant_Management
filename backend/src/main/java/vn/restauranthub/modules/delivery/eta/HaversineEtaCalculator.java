package vn.restauranthub.modules.delivery.eta;

import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
public class HaversineEtaCalculator implements EtaCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double ROAD_DISTANCE_FACTOR = 1.3;
    private static final double AVERAGE_SPEED_KMH = 20.0;

    @Override
    public EtaEstimate calculate(GeoPoint origin, GeoPoint destination) {
        double straightKm = haversineKm(origin, destination);
        double roadKm = Math.round(straightKm * ROAD_DISTANCE_FACTOR * 100.0) / 100.0;
        if (roadKm <= 0.0) {
            return new EtaEstimate(0.0, Duration.ZERO);
        }
        long seconds = Math.max(60L, Math.round((roadKm / AVERAGE_SPEED_KMH) * 3600.0));
        return new EtaEstimate(roadKm, Duration.ofSeconds(seconds));
    }

    private double haversineKm(GeoPoint a, GeoPoint b) {
        double dLat = Math.toRadians(b.latitude() - a.latitude());
        double dLon = Math.toRadians(b.longitude() - a.longitude());
        double lat1 = Math.toRadians(a.latitude());
        double lat2 = Math.toRadians(b.latitude());

        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1.0, Math.sqrt(h)));
    }
}
