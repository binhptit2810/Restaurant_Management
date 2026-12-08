package vn.restauranthub.modules.report.export;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class CsvReportExporter implements ReportExporter {

    @Override
    public String contentType() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public String fileExtension() {
        return "csv";
    }

    @Override
    public byte[] export(ReportTable table) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatRow(table.headers())).append("\r\n");
        for (List<String> row : table.rows()) {
            sb.append(formatRow(row)).append("\r\n");
        }
        // TODO(report): Add Apache POI ExcelReportExporter behind app.features.excel-export, xem docs/module-checklist.md
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String formatRow(List<String> cells) {
        return cells.stream().map(this::escapeCsv).collect(Collectors.joining(","));
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuoting = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!needsQuoting) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
