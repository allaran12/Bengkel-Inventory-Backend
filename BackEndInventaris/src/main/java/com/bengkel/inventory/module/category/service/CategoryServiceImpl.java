package com.bengkel.inventory.module.category.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.category.dto.CategoryCreateRequest;
import com.bengkel.inventory.module.category.dto.CategoryResponse;
import com.bengkel.inventory.module.category.dto.CategoryUpdateRequest;
import com.bengkel.inventory.module.category.entity.Category;
import com.bengkel.inventory.module.category.mapper.CategoryMapper;
import com.bengkel.inventory.module.category.repository.CategoryRepository;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "id", "namaKategori", "namaKategori", "status", "status");

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final AuditLogService auditLogService;

    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper,
            AuditLogService auditLogService) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    public PageResponse<CategoryResponse> findAll(String nama, EntityStatus status, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Parameter halaman tidak valid");
        }
        String[] sortParts = (sort == null || sort.isBlank() ? "namaKategori,asc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(sortParts[0]);
        if (property == null || sortParts.length > 2
                || (sortParts.length == 2 && !sortParts[1].equalsIgnoreCase("asc") && !sortParts[1].equalsIgnoreCase("desc"))) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan kategori tidak valid");
        }
        Sort.Direction direction = sortParts.length == 2 && sortParts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Specification<Category> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            if (nama != null && !nama.isBlank()) {
                predicates = builder.and(predicates, builder.like(builder.lower(root.get("namaKategori")),
                        "%" + nama.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            return predicates;
        };
        Page<Category> result = categoryRepository.findAll(specification,
                PageRequest.of(page, size, Sort.by(direction, property)));
        String sortDescription = property + "," + direction.name().toLowerCase(Locale.ROOT);
        return new PageResponse<>(result.getContent().stream().map(categoryMapper::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(), sortDescription);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse create(CategoryCreateRequest request) {
        String name = request.namaKategori().trim();
        if (categoryRepository.existsByNamaKategoriIgnoreCase(name)) {
            throw new DuplicateDataException("Nama kategori sudah digunakan");
        }
        Category category = categoryRepository.save(new Category(name, EntityStatus.ACTIVE));
        auditLogService.record(AuditAction.CREATE, "categories", category.getId(), "Kategori dibuat: " + name);
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CategoryResponse update(Long id, CategoryUpdateRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan"));
        String name = request.namaKategori().trim();
        if (categoryRepository.existsByNamaKategoriIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateDataException("Nama kategori sudah digunakan");
        }
        EntityStatus previousStatus = category.getStatus();
        boolean nameChanged = !category.getNamaKategori().equals(name);
        boolean statusChanged = previousStatus != request.status();
        category.update(name, request.status());
        categoryRepository.save(category);
        if (nameChanged) {
            auditLogService.record(AuditAction.UPDATE, "categories", id, "Nama kategori diubah menjadi: " + name);
        }
        if (statusChanged) {
            auditLogService.record(AuditAction.STATUS_CHANGE, "categories", id,
                    "Status kategori diubah dari " + previousStatus + " menjadi " + request.status());
        }
        return categoryMapper.toResponse(category);
    }
}
