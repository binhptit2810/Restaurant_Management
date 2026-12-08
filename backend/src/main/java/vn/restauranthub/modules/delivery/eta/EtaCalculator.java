package vn.restauranthub.modules.delivery.eta;

import java.time.Duration;

public interface EtaCalculator {

    EtaEstimate calculate(GeoPoint origin, GeoPoint destination);

    record GeoPoint(double latitude, double longitude) {
    }

    record EtaEstimate(double roadDistanceKm, Duration estimatedDuration) {
    }
}
