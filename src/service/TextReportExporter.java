package service;

import java.io.IOException;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TextReportExporter {
    public String format(MonthlyReport report) {
        String occupancy = report.occupancyRate().movePointRight(2)
            .setScale(2, RoundingMode.HALF_UP).toPlainString();
        return "HotelHub report for " + report.month() + System.lineSeparator()
            + "Occupancy: " + occupancy + "%" + System.lineSeparator()
            + "Revenue: " + report.revenue() + " USD" + System.lineSeparator();
    }

    public void export(MonthlyReport report, Path path) throws IOException {
        Files.writeString(path, format(report));
    }
}
