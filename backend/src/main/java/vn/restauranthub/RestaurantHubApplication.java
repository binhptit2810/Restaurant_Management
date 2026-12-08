package vn.restauranthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RestaurantHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantHubApplication.class, args);
    }
}
