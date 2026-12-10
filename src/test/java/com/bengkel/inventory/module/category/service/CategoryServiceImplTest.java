package com.bengkel.inventory.module.category.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.category.dto.CategoryCreateRequest;
import com.bengkel.inventory.module.category.dto.CategoryUpdateRequest;
import com.bengkel.inventory.module.category.entity.Category;
import com.bengkel.inventory.module.category.mapper.CategoryMapper;
import com.bengkel.inventory.module.category.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private AuditLogService auditLogService;

    private CategoryServiceImpl categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryServiceImpl(categoryRepository, new CategoryMapper(), auditLogService);
    }

    @Test
    void createTrimsNameAndAuditsCreation() {
        when(categoryRepository.existsByNamaKategoriIgnoreCase("Oli")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = categoryService.create(new CategoryCreateRequest(" Oli "));

        assertEquals("Oli", result.namaKategori());
        assertEquals(EntityStatus.ACTIVE, result.status());
        verify(auditLogService).record(AuditAction.CREATE, "categories", null, "Kategori dibuat: Oli");
    }

    @Test
    void createRejectsCaseInsensitiveDuplicate() {
        when(categoryRepository.existsByNamaKategoriIgnoreCase("oli")).thenReturn(true);

        assertThrows(DuplicateDataException.class,
                () -> categoryService.create(new CategoryCreateRequest("oli")));
    }

    @Test
    void updateAuditsStatusChange() {
        Category category = new Category("Oli", EntityStatus.ACTIVE);
        when(categoryRepository.findById(7L)).thenReturn(java.util.Optional.of(category));
        when(categoryRepository.existsByNamaKategoriIgnoreCaseAndIdNot("Oli Baru", 7L)).thenReturn(false);
        when(categoryRepository.save(category)).thenReturn(category);

        var result = categoryService.update(7L, new CategoryUpdateRequest("Oli Baru", EntityStatus.INACTIVE));

        assertEquals(EntityStatus.INACTIVE, result.status());
        verify(auditLogService).record(AuditAction.UPDATE, "categories", 7L, "Nama kategori diubah menjadi: Oli Baru");
        verify(auditLogService).record(AuditAction.STATUS_CHANGE, "categories", 7L,
                "Status kategori diubah dari ACTIVE menjadi INACTIVE");
    }
}
