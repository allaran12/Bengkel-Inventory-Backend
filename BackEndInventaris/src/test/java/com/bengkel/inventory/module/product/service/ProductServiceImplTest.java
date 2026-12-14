package com.bengkel.inventory.module.product.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.category.entity.Category;
import com.bengkel.inventory.module.category.repository.CategoryRepository;
import com.bengkel.inventory.module.pricehistory.service.PriceHistoryService;
import com.bengkel.inventory.module.product.dto.ProductCreateRequest;
import com.bengkel.inventory.module.product.dto.ProductUpdateRequest;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.mapper.ProductMapper;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private PriceHistoryService priceHistoryService;
    @Mock private AuditLogService auditLogService;
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, categoryRepository, new ProductMapper(),
                priceHistoryService, auditLogService);
    }

    @Test
    void create_productNew_startsWithZeroStock() {
        when(productRepository.existsByKodeBarangIgnoreCase("OLI-001")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(new Category("Oli", EntityStatus.ACTIVE)));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = productService.create(createRequest());

        assertEquals(0, response.stok());
        assertEquals(new BigDecimal("50000.00"), response.hargaBeli());
        verify(auditLogService).record(AuditAction.CREATE, "products", null, "Barang dibuat: OLI-001");
    }

    @Test
    void create_duplicateCode_throwsConflictException() {
        when(productRepository.existsByKodeBarangIgnoreCase("OLI-001")).thenReturn(true);

        assertThrows(DuplicateDataException.class, () -> productService.create(createRequest()));
    }

    @Test
    void create_inactiveCategory_rejectsProduct() {
        when(productRepository.existsByKodeBarangIgnoreCase("OLI-001")).thenReturn(false);
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(new Category("Oli", EntityStatus.INACTIVE)));

        assertThrows(BusinessException.class, () -> productService.create(createRequest()));
    }

    @Test
    void update_priceChanged_recordsOnlyChangedPricesAndAudit() {
        Category category = new Category("Oli", EntityStatus.ACTIVE);
        Product product = new Product("OLI-001", "Oli Motor", category, "botol",
                new BigDecimal("50000.00"), new BigDecimal("65000.00"), 5);
        when(productRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.findLatestSuppliers(any(), any())).thenReturn(List.of());
        when(productRepository.save(product)).thenReturn(product);

        var response = productService.update(7L, new ProductUpdateRequest("Oli Motor", 2L, "botol",
                new BigDecimal("52000.00"), new BigDecimal("65000.00"), 5));

        assertEquals(0, response.stok());
        verify(priceHistoryService).recordIfChanged(product, PriceType.BELI,
                new BigDecimal("50000.00"), new BigDecimal("52000.00"), null);
        verify(priceHistoryService, never()).recordIfChanged(product, PriceType.JUAL,
                new BigDecimal("65000.00"), new BigDecimal("65000.00"), null);
        verify(auditLogService).record(org.mockito.ArgumentMatchers.eq(AuditAction.PRICE_CHANGE),
                org.mockito.ArgumentMatchers.eq("products"), org.mockito.ArgumentMatchers.eq(7L), any());
    }

    @Test
    void update_pricesUnchanged_doesNotRecordPriceHistory() {
        Category category = new Category("Oli", EntityStatus.ACTIVE);
        Product product = new Product("OLI-001", "Oli Motor", category, "botol",
                new BigDecimal("50000.00"), new BigDecimal("65000.00"), 5);
        when(productRepository.findByIdForUpdate(7L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.findLatestSuppliers(any(), any())).thenReturn(List.of());

        productService.update(7L, new ProductUpdateRequest("Oli Motor", 2L, "botol",
                new BigDecimal("50000.00"), new BigDecimal("65000.00"), 5));

        verify(priceHistoryService, never()).recordIfChanged(any(), any(), any(), any(), any());
        verify(auditLogService, never()).record(org.mockito.ArgumentMatchers.eq(AuditAction.PRICE_CHANGE),
                any(), any(), any());
    }

    private ProductCreateRequest createRequest() {
        return new ProductCreateRequest(" OLI-001 ", " Oli Motor ", 2L, " botol ",
                new BigDecimal("50000.00"), new BigDecimal("65000.00"), 5);
    }
}
