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
        for (var item : request.items()) {
            if ((item.productId() == null) == (item.barangBaru() == null)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                        "Pilih barang yang ada atau isi satu barcode baru.");
            }
            if (item.hargaGrosir() == null && item.hargaBeli() == null) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Total harga grosir wajib diisi.");
            }
            if (item.barangBaru() != null) continue;
            if (!productIds.add(item.productId())) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                        "Barang yang sama tidak boleh dicatat dua kali. Gabungkan jumlahnya.");
            }
        }
    }
}
