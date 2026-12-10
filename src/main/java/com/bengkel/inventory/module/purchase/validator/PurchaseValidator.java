package com.bengkel.inventory.module.purchase.validator;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import java.util.HashSet;
import org.springframework.stereotype.Component;

@Component
public class PurchaseValidator {
    public void validate(PurchaseCreateRequest request) {
        if (request.items().isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pembelian minimal berisi satu barang");
        }
        var productIds = new HashSet<Long>();
        for (int index = 0; index < request.items().size(); index++) {
            if (!productIds.add(request.items().get(index).productId())) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                        "Barang yang sama tidak boleh dicatat dua kali. Gabungkan jumlahnya.");
            }
        }
    }
}
