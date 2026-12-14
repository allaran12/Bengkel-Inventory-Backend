package com.bengkel.inventory.common.util;

import java.math.BigDecimal;

public final class CsvField {
    private CsvField() {
    }

    public static String quote(Object value) {
        String field = value == null ? "" : value instanceof BigDecimal decimal
                ? decimal.toPlainString() : value.toString();
        if (!(value instanceof Number) && needsTextPrefix(field)) {
            field = "'" + field;
        }
        return '"' + field.replace("\"", "\"\"") + '"';
    }

    private static boolean needsTextPrefix(String field) {
        if (field.isEmpty()) return false;
        char first = field.charAt(0);
        if (first == '\t' || first == '\r' || first == '\n') return true;
        String leading = field.stripLeading();
        return !leading.isEmpty() && "=+-@\uFEFF".indexOf(leading.charAt(0)) >= 0;
    }
}
