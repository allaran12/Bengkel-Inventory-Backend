package com.bengkel.inventory.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyUtilTest {

    @Test
    void multiply_roundsHalfUpToTwoDecimalPlaces() {
        assertEquals(new BigDecimal("1.01"), MoneyUtil.multiply(new BigDecimal("0.505"), 2));
    }

    @Test
    void normalize_addsTwoDecimalPlaces() {
        assertEquals(new BigDecimal("12.30"), MoneyUtil.normalize(new BigDecimal("12.3")));
    }
}
