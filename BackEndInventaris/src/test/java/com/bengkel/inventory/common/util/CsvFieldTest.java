package com.bengkel.inventory.common.util;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CsvFieldTest {
    @Test
    void preservesNumericValuesAndEscapesText() {
        assertThat(CsvField.quote(new BigDecimal("-123.45"))).isEqualTo("\"-123.45\"");
        assertThat(CsvField.quote("-123.45")).isEqualTo("\"'-123.45\"");
        assertThat(CsvField.quote("\tTelepon")).isEqualTo("\"'\tTelepon\"");
        assertThat(CsvField.quote("Bengkel, \"Maju\"\nLancár")).isEqualTo("\"Bengkel, \"\"Maju\"\"\nLancár\"");
    }
}
