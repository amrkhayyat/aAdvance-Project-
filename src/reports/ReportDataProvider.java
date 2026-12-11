
package reports;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface ReportDataProvider {

    int getTotalRooms();

    int countOccupiedRoomNights(LocalDate from, LocalDate to);

    BigDecimal getTotalPayments(LocalDate from, LocalDate to);

    BigDecimal getTotalRefunds(LocalDate from, LocalDate to);
}
