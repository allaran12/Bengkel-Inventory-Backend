package com.bengkel.inventory.module.stock.service;

import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.InsufficientStockException;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.stock.entity.StockMovement;
import com.bengkel.inventory.module.stock.repository.StockMovementRepository;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockServiceImpl implements StockService {
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;
    private final CurrentUserProvider currentUserProvider;

    public StockServiceImpl(ProductRepository productRepository, StockMovementRepository movementRepository,
            CurrentUserProvider currentUserProvider) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public Product increase(Long productId, int jumlah, MovementType tipe, Long sumberId, java.math.BigDecimal total) {
        if (jumlah <= 0 || tipe != MovementType.PURCHASE_IN) {
            throw new IllegalArgumentException("Jenis mutasi masuk atau jumlah tidak valid");
        }
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        int before = product.getStok();
        try {
            int after = Math.addExact(before, jumlah);
            product.receiveCost(jumlah, total);
            product.setStok(after);
        } catch (ArithmeticException exception) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Jumlah stok melebihi batas sistem");
        }
        productRepository.save(product);
        movementRepository.save(new StockMovement(product, tipe, sumberId, jumlah, before, product.getStok(),
                LocalDateTime.now(), currentUserProvider.getCurrentUser()));
        return product;
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public Product decrease(Long productId, int jumlah, MovementType tipe, Long sumberId) {
        if (jumlah <= 0 || tipe != MovementType.SALE_OUT && tipe != MovementType.ADJUSTMENT_OUT) {
            throw new IllegalArgumentException("Jenis mutasi keluar atau jumlah tidak valid");
        }
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        int before = product.getStok();
        if (before < jumlah) throw new InsufficientStockException(product.getNamaBarang(), before, jumlah);
        product.releaseCost(jumlah);
        product.setStok(before - jumlah);
        productRepository.save(product);
        movementRepository.save(new StockMovement(product, tipe, sumberId, jumlah, before, product.getStok(),
                LocalDateTime.now(), currentUserProvider.getCurrentUser()));
        return product;
    }

    @Override @Transactional(rollbackFor = Exception.class)
    public Product adjust(Long productId, int stokFisik, Long sumberId) {
        if (stokFisik < 0) throw new IllegalArgumentException("Stok fisik tidak boleh negatif");
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        int before = product.getStok();
        int difference = stokFisik - before;
        if (difference > 0) throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                "Penambahan stok hanya melalui pembelian dari supplier.");
        if (difference == 0) return product;
        product.releaseCost(-difference);
        product.setStok(stokFisik);
        productRepository.save(product);
        MovementType type = MovementType.ADJUSTMENT_OUT;
        movementRepository.save(new StockMovement(product, type, sumberId, Math.abs(difference), before, stokFisik,
                LocalDateTime.now(), currentUserProvider.getCurrentUser()));
        return product;
    }
}
