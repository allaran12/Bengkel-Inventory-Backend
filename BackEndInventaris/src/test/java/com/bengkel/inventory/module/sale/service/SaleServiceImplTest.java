package com.bengkel.inventory.module.sale.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.sale.dto.SaleCreateRequest;
import com.bengkel.inventory.module.sale.dto.SaleItemRequest;
import com.bengkel.inventory.module.sale.mapper.SaleMapper;
import com.bengkel.inventory.module.sale.repository.SaleRepository;
import com.bengkel.inventory.module.sale.validator.SaleValidator;
import com.bengkel.inventory.module.stock.service.StockService;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class SaleServiceImplTest {
    @Mock private SaleRepository saleRepository;
    @Mock private ProductRepository productRepository;
    @Mock private StockService stockService;
    @Mock private AuditLogService auditLogService;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private User user;
    private SaleServiceImpl service;
    private Product product;

    @BeforeEach
    void setup() {
        service = new SaleServiceImpl(saleRepository, productRepository, new SaleMapper(), new SaleValidator(),
                stockService, auditLogService, currentUserProvider);
        product = new Product("OLI-001", "Oli Motor", null, "botol", new BigDecimal("100.00"),
                new BigDecimal("150.00"), 0);
        ReflectionTestUtils.setField(product, "id", 7L);
        product.setStok(5);
        product.approvePrices(new BigDecimal("150.00"), new BigDecimal("140.00"));
    }

    @Test
    void createUsesCurrentCostSnapshotForProfit() {
        when(productRepository.findAllByIdForUpdate(List.of(7L))).thenReturn(List.of(product));
        when(currentUserProvider.getCurrentUser()).thenReturn(user);
        when(saleRepository.saveAndFlush(any())).thenAnswer(invocation -> {
            Object sale = invocation.getArgument(0);
            if (ReflectionTestUtils.getField(sale, "id") == null) ReflectionTestUtils.setField(sale, "id", 42L);
            return sale;
        });

        var response = service.create(new SaleCreateRequest(LocalDateTime.of(2026, 12, 11, 10, 30),
                List.of(new SaleItemRequest(7L, 2, new BigDecimal("140.00")))));

        assertEquals("PJ-" + response.tanggal().toLocalDate().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-000042", response.nomorTransaksi());
        assertEquals(new BigDecimal("280.00"), response.total());
        assertEquals(new BigDecimal("200.00"), response.totalModal());
        assertEquals(new BigDecimal("80.00"), response.totalKeuntungan());
        assertEquals(new BigDecimal("100.00"), response.details().get(0).hargaModal());
        verify(stockService).decrease(7L, 2, MovementType.SALE_OUT, 42L);
        verify(auditLogService).record(AuditAction.CREATE, "sales", 42L, "PJ-" + response.tanggal().toLocalDate().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-000042");
    }
}

