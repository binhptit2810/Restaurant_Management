package vn.restauranthub.modules.report.export;

import java.util.List;

public interface ReportExporter {

    String contentType();

    String fileExtension();

    byte[] export(ReportTable table);

    record ReportTable(String title, List<String> headers, List<List<String>> rows) {
    }
}
