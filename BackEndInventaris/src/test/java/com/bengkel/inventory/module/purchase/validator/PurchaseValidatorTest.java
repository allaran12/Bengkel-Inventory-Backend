package com.bengkel.inventory.module.purchase.validator;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import com.bengkel.inventory.module.purchase.dto.PurchaseItemRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class PurchaseValidatorTest {
    private final PurchaseValidator validator = new PurchaseValidator();

    @Test
    void validate_duplicateProduct_rejectsPurchase() {
        var item = new PurchaseItemRequest(7L, 2, new BigDecimal("10.00"));
        var request = new PurchaseCreateRequest(1L, LocalDateTime.now(), List.of(item, item));
        assertThrows(BusinessException.class, () -> validator.validate(request));
    }
}
