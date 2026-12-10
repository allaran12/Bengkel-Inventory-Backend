package com.bengkel.inventory.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TransactionNumberGenerator {
    private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private TransactionNumberGenerator() { }
    public static String purchase(LocalDate date, Long id) {
        return "PB-" + DATE.format(date) + "-" + String.format(Locale.ROOT, "%06d", id);
    }
    public static String sale(LocalDate date, Long id) {
        return "PJ-" + DATE.format(date) + "-" + String.format(Locale.ROOT, "%06d", id);
    }
}
