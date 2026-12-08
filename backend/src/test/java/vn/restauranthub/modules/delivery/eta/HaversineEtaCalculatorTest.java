package vn.restauranthub.modules.delivery.eta;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import vn.restauranthub.modules.delivery.eta.EtaCalculator.EtaEstimate;
import vn.restauranthub.modules.delivery.eta.EtaCalculator.GeoPoint;

class HaversineEtaCalculatorTest {

    private final HaversineEtaCalculator calculator = new HaversineEtaCalculator();

    @Test
    void calculatesRoadDistanceAndEtaBetweenTwoHoChiMinhPoints() {
        // Nguyen Hue (Q1) to Tan Son Nhat Airport (~6.5 km straight line)
        GeoPoint restaurant = new GeoPoint(10.773412, 106.703721);
        GeoPoint customer = new GeoPoint(10.818463, 106.658825);

        EtaEstimate estimate = calculator.calculate(restaurant, customer);

        assertThat(estimate.roadDistanceKm()).isBetween(8.0, 11.0);
        assertThat(estimate.estimatedDuration()).isBetween(Duration.ofMinutes(20), Duration.ofMinutes(35));
    }

    @Test
    void returnsZeroForIdenticalCoordinates() {
        GeoPoint point = new GeoPoint(10.773412, 106.703721);

        EtaEstimate estimate = calculator.calculate(point, point);

        assertThat(estimate.roadDistanceKm()).isZero();
        assertThat(estimate.estimatedDuration()).isEqualTo(Duration.ZERO);
    }
}
