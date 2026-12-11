
package ui;

import reports.ReportService;
import reports.ReportSnapshot;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Objects;

public class Manager {

    private final ReportService reportService;

    public Manager(ReportService reportService) {
        this.reportService =
                Objects.requireNonNull(reportService);
    }

    public ReportSnapshot generateReport(
            LocalDate from,
            LocalDate to) {

        return reportService.generateReport(from, to);
    }

    public void viewReport(
            LocalDate from,
            LocalDate to) {

        ReportSnapshot report =
                reportService.generateReport(from, to);

        reportService.printReport(report);
    }

    public void exportReport(
            LocalDate from,
            LocalDate to,
            Path filePath) throws IOException {

        ReportSnapshot report =
                reportService.generateReport(from, to);

        reportService.exportReport(report, filePath);
    }
}
