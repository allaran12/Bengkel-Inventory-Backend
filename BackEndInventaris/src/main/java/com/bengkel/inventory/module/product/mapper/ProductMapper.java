package com.bengkel.inventory.module.product.mapper;

import com.bengkel.inventory.module.product.dto.ProductResponse;
import com.bengkel.inventory.module.product.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product, String namaSupplierTerakhir) {
        return new ProductResponse(product.getId(), product.getKodeBarang(), product.getNamaBarang(),
                product.getCategory().getId(), product.getCategory().getNamaKategori(), product.getSatuan(),
                product.getHargaBeli(), product.getHargaJual(), product.getStok(), product.getStokMinimum(),
                product.isLowStock(), product.getStatus(), namaSupplierTerakhir,
                product.getHargaDiskon(), product.isHargaDisetujui());
    }
}
