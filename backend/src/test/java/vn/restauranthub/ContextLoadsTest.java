package vn.restauranthub;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import vn.restauranthub.support.AbstractIntegrationTest;

class ContextLoadsTest extends AbstractIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoadsWithRealMySql84AndUtcCharset() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "SELECT VERSION(), @@character_set_server, @@collation_server, @@time_zone")) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getString(1)).startsWith("8.4");
            assertThat(rs.getString(2)).isEqualTo("utf8mb4");
            assertThat(rs.getString(3)).isEqualTo("utf8mb4_unicode_ci");
            assertThat(rs.getString(4)).isEqualTo("+00:00");
        }
    }
}
