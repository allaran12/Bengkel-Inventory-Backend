package com.bengkel.inventory.module.supplier.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.supplier.dto.SupplierCreateRequest;
import com.bengkel.inventory.module.supplier.dto.SupplierUpdateRequest;
import com.bengkel.inventory.module.supplier.entity.Supplier;
import com.bengkel.inventory.module.supplier.mapper.SupplierMapper;
import com.bengkel.inventory.module.supplier.repository.SupplierRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupplierServiceImplTest {

    @Mock private SupplierRepository supplierRepository;
    @Mock private AuditLogService auditLogService;
    private SupplierServiceImpl supplierService;

    @BeforeEach
    void setUp() {
        supplierService = new SupplierServiceImpl(supplierRepository, new SupplierMapper(), auditLogService);
    }

    @Test
    void createTrimsFieldsAndAuditsCreation() {
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = supplierService.create(new SupplierCreateRequest(" CV Oli ", " Jalan A ", " 0812 "));

        assertEquals("CV Oli", result.namaSupplier());
        assertEquals("Jalan A", result.alamat());
        assertEquals("0812", result.telepon());
        assertEquals(EntityStatus.ACTIVE, result.status());
        verify(auditLogService).record(AuditAction.CREATE, "suppliers", null, "Supplier dibuat: CV Oli");
    }

    @Test
    void updateAuditsDataAndStatusChanges() {
        Supplier supplier = new Supplier("CV Oli", "Alamat lama", "0812", EntityStatus.ACTIVE);
        when(supplierRepository.findById(3L)).thenReturn(Optional.of(supplier));
        when(supplierRepository.save(supplier)).thenReturn(supplier);

        var result = supplierService.update(3L,
                new SupplierUpdateRequest("CV Oli Baru", "Alamat baru", "0813", EntityStatus.INACTIVE));

        assertEquals("CV Oli Baru", result.namaSupplier());
        assertEquals(EntityStatus.INACTIVE, result.status());
        verify(auditLogService).record(AuditAction.UPDATE, "suppliers", 3L, "Data supplier diperbarui: CV Oli Baru");
        verify(auditLogService).record(AuditAction.STATUS_CHANGE, "suppliers", 3L,
                "Status supplier diubah dari ACTIVE menjadi INACTIVE");
    }

    @Test
    void updateMissingSupplierThrowsNotFound() {
        when(supplierRepository.findById(3L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> supplierService.update(3L,
                new SupplierUpdateRequest("CV Oli", null, null, EntityStatus.ACTIVE)));
    }
}
