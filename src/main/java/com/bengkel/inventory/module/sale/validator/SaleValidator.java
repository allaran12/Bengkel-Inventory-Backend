package com.bengkel.inventory.module.sale.validator;

import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.module.sale.dto.SaleCreateRequest;
import java.util.HashSet;
import org.springframework.stereotype.Component;

@Component
public class SaleValidator {
    public void validate(SaleCreateRequest request) {
        if (request.items().isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                "Penjualan minimal berisi satu barang");
        var productIds = new HashSet<Long>();
        for (var item : request.items()) {
            if (!productIds.add(item.productId())) throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                    "Barang yang sama tidak boleh dicatat dua kali. Gabungkan jumlahnya.");
        }
    }
}
