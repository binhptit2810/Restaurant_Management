package vn.restauranthub;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManagerFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vn.restauranthub.support.AbstractIntegrationTest;

class ContextLoadsTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void contextLoadsWithRealMySql84FlywayV1ToV9And33EntitiesValidated() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            try (ResultSet rs = statement.executeQuery(
                    "SELECT VERSION(), @@character_set_server, @@collation_server, @@time_zone")) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getString(1)).startsWith("8.4");
                assertThat(rs.getString(2)).isEqualTo("utf8mb4");
                assertThat(rs.getString(3)).isEqualTo("utf8mb4_unicode_ci");
                assertThat(rs.getString(4)).isEqualTo("+00:00");
            }

            List<String> tables = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery(
                    "SELECT table_name FROM information_schema.tables "
                            + "WHERE table_schema = DATABASE() AND table_name <> 'flyway_schema_history'")) {
                while (rs.next()) {
                    tables.add(rs.getString(1));
                }
            }
            assertThat(tables).hasSize(33);

            try (ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM roles")) {
                assertThat(rs.next()).isTrue();
                assertThat(rs.getInt(1)).isEqualTo(7);
            }
        }

        assertThat(entityManagerFactory.getMetamodel().getEntities()).hasSize(33);
    }
}
