package vn.restauranthub.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MySQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("restauranthub_test")
            .withUsername("test_user")
            .withPassword("testpass123")
            .withCommand(
                    "--character-set-server=utf8mb4",
                    "--collation-server=utf8mb4_unicode_ci",
                    "--default-time-zone=+00:00"
            );

    static {
        MYSQL.start();
    }

    @Bean(destroyMethod = "")
    @ServiceConnection
    public MySQLContainer<?> mysqlContainer() {
        return MYSQL;
    }
}
