package vn.restauranthub.modules.report.export;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import vn.restauranthub.modules.report.export.ReportExporter.ReportTable;

class CsvReportExporterTest {

    private final CsvReportExporter exporter = new CsvReportExporter();

    @Test
    void exportsUtf8CsvWithProperQuotingForCommasAndQuotes() {
        ReportTable table = new ReportTable(
                "Revenue",
                List.of("OrderCode", "Item", "TotalVnd"),
                List.of(
                        List.of("ORD-001", "Gà rán, giòn cay", "65000"),
                        List.of("ORD-002", "Cơm \"đặc biệt\"", "59000")
                )
        );

        byte[] bytes = exporter.export(table);
        String csv = new String(bytes, StandardCharsets.UTF_8);

        assertThat(exporter.fileExtension()).isEqualTo("csv");
        assertThat(exporter.contentType()).contains("text/csv");
        assertThat(csv).contains("OrderCode,Item,TotalVnd\r\n");
        assertThat(csv).contains("ORD-001,\"Gà rán, giòn cay\",65000\r\n");
        assertThat(csv).contains("ORD-002,\"Cơm \"\"đặc biệt\"\"\",59000\r\n");
    }
}
