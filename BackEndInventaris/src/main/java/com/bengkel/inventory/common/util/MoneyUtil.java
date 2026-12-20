package com.bengkel.inventory.common.util;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtil {

    public static final int SCALE = 2;

    private MoneyUtil() {
    }

    public static void checkLimit(BigDecimal amount) {
        if (amount.abs().compareTo(new BigDecimal("9999999999999.99")) > 0) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                    "Total transaksi melebihi Rp 9.999.999.999.999,99. Periksa jumlah dan harga.");
        }
    }

    public static BigDecimal multiply(BigDecimal price, int quantity) {
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal normalize(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
