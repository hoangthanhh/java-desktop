package QLTV.Util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FineUtil {

    private static final double FINE_PER_DAY = 5000.0;

    private FineUtil() {} 

    public static double calculateFine(LocalDate dueDate, LocalDate actualDate) {

        if (dueDate == null || actualDate == null)
            return 0;

        long daysLate = ChronoUnit.DAYS.between(dueDate, actualDate);

        return Math.max(0, daysLate * FINE_PER_DAY);
    }
}