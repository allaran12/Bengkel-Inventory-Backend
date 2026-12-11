package com.bengkel.inventory.module.purchase.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.pricehistory.service.PriceHistoryService;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import com.bengkel.inventory.module.purchase.dto.PurchaseItemRequest;
import com.bengkel.inventory.module.purchase.entity.Purchase;
import com.bengkel.inventory.module.purchase.mapper.PurchaseMapper;
import com.bengkel.inventory.module.purchase.repository.PurchaseRepository;
import com.bengkel.inventory.module.purchase.validator.PurchaseValidator;
import com.bengkel.inventory.module.stock.service.StockService;
import com.bengkel.inventory.module.supplier.entity.Supplier;
import com.bengkel.inventory.module.supplier.repository.SupplierRepository;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceImplTest {
    @Mock private PurchaseRepository purchaseRepository;
    @Mock private SupplierRepository supplierRepository;
    @Mock private ProductRepository productRepository;
    @Mock private StockService stockService;
    @Mock private PriceHistoryService priceHistoryService;
    @Mock private AuditLogService auditLogService;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private User user;
    private PurchaseServiceImpl service;
    private Product product;
    private Supplier supplier;

    @BeforeEach
    void setup() {
        service = new PurchaseServiceImpl(purchaseRepository, supplierRepository, productRepository,
                new PurchaseMapper(), new PurchaseValidator(), stockService, priceHistoryService,
                auditLogService, currentUserProvider);
        product = new Product("OLI-001", "Oli Motor", null, "botol",
                new BigDecimal("100.00"), new BigDecimal("150.00"), 0);
        ReflectionTestUtils.setField(product, "id", 7L);
        supplier = new Supplier("Supplier Satu", null, null, EntityStatus.ACTIVE);
        ReflectionTestUtils.setField(supplier, "id", 1L);
    }

    @Test
    void create_changedPurchasePrice_recordsHistoryAndIncrementsStock() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));
        when(productRepository.findAllByIdForUpdate(List.of(7L))).thenReturn(List.of(product));
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(priceHistoryService.recordIfChanged(product, PriceType.BELI,
                new BigDecimal("100.00"), new BigDecimal("120.00"), 15L)).thenReturn(true);
        when(stockService.increase(7L, 3, MovementType.PURCHASE_IN, 15L)).thenReturn(product);
        when(purchaseRepository.saveAndFlush(any(Purchase.class))).thenAnswer(invocation -> {
            Purchase purchase = invocation.getArgument(0);
            ReflectionTestUtils.setField(purchase, "id", 15L);
            return purchase;
        });

        var response = service.create(new PurchaseCreateRequest(1L, LocalDateTime.of(2026, 12, 10, 9, 0),
                List.of(new PurchaseItemRequest(7L, 3, new BigDecimal("120.00")))));

        assertEquals("PB-20261210-000015", response.nomorTransaksi());
        assertEquals(new BigDecimal("360.00"), response.total());
        verify(stockService).increase(7L, 3, MovementType.PURCHASE_IN, 15L);
        verify(priceHistoryService).recordIfChanged(product, PriceType.BELI,
                new BigDecimal("100.00"), new BigDecimal("120.00"), 15L);
        assertEquals(new BigDecimal("120.00"), product.getHargaBeli());
        verify(auditLogService).record(AuditAction.CREATE, "purchases", 15L, "PB-20261210-000015");
    }
}
