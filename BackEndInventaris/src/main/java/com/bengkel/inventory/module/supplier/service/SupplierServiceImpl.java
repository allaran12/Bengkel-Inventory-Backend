package com.bengkel.inventory.module.supplier.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.supplier.dto.SupplierCreateRequest;
import com.bengkel.inventory.module.supplier.dto.SupplierResponse;
import com.bengkel.inventory.module.supplier.dto.SupplierUpdateRequest;
import com.bengkel.inventory.module.supplier.entity.Supplier;
import com.bengkel.inventory.module.supplier.mapper.SupplierMapper;
import com.bengkel.inventory.module.supplier.repository.SupplierRepository;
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
public class SupplierServiceImpl implements SupplierService {

    private static final Map<String, String> SORT_FIELDS = Map.of(
            "id", "id", "namaSupplier", "namaSupplier", "telepon", "telepon", "alamat", "alamat", "status", "status");

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;
    private final AuditLogService auditLogService;

    public SupplierServiceImpl(SupplierRepository supplierRepository, SupplierMapper supplierMapper,
            AuditLogService auditLogService) {
        this.supplierRepository = supplierRepository;
        this.supplierMapper = supplierMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    public PageResponse<SupplierResponse> findAll(String keyword, EntityStatus status, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Parameter halaman tidak valid");
        }
        String[] sortParts = (sort == null || sort.isBlank() ? "namaSupplier,asc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(sortParts[0]);
        if (property == null || sortParts.length > 2
                || (sortParts.length == 2 && !sortParts[1].equalsIgnoreCase("asc")
                && !sortParts[1].equalsIgnoreCase("desc"))) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan supplier tidak valid");
        }
        Sort.Direction direction = sortParts.length == 2 && sortParts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Specification<Supplier> specification = (root, query, builder) -> {
            var predicates = builder.conjunction();
            if (status != null) {
                predicates = builder.and(predicates, builder.equal(root.get("status"), status));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates = builder.and(predicates, builder.or(
                        builder.like(builder.lower(root.get("namaSupplier")), pattern),
                        builder.like(builder.lower(root.get("telepon")), pattern)));
            }
            return predicates;
        };
        Page<Supplier> result = supplierRepository.findAll(specification,
                PageRequest.of(page, size, Sort.by(direction, property)));
        return new PageResponse<>(result.getContent().stream().map(supplierMapper::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(), property + "," + direction.name().toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierResponse create(SupplierCreateRequest request) {
        String name = normalizedName(request.namaSupplier());
        checkUniqueName(name, null);
        Supplier supplier = supplierRepository.save(new Supplier(name, clean(request.alamat()), clean(request.telepon()),
                EntityStatus.ACTIVE));
        auditLogService.record(AuditAction.CREATE, "suppliers", supplier.getId(), "Supplier dibuat: " + name);
        return supplierMapper.toResponse(supplier);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SupplierResponse update(Long id, SupplierUpdateRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        String name = normalizedName(request.namaSupplier());
        EntityStatus previousStatus = supplier.getStatus();
        boolean nameChanged = !supplier.getNamaSupplier().replaceAll("(?U)\\s+", " ").trim().equals(name);
        if (nameChanged) checkUniqueName(name, id);
        else name = supplier.getNamaSupplier();
        boolean addressChanged = !java.util.Objects.equals(supplier.getAlamat(), clean(request.alamat()));
        boolean phoneChanged = !java.util.Objects.equals(supplier.getTelepon(), clean(request.telepon()));
        boolean statusChanged = previousStatus != request.status();
        supplier.update(name, clean(request.alamat()), clean(request.telepon()), request.status());
        supplierRepository.save(supplier);
        if (nameChanged || addressChanged || phoneChanged) {
            auditLogService.record(AuditAction.UPDATE, "suppliers", id, "Data supplier diperbarui: " + name);
        }
        if (statusChanged) {
            auditLogService.record(AuditAction.STATUS_CHANGE, "suppliers", id,
                    "Status supplier diubah dari " + previousStatus + " menjadi " + request.status());
        }
        return supplierMapper.toResponse(supplier);
    }

    private String normalizedName(String value) {
        String name = value.replaceAll("(?U)\\s+", " ").trim();
        if (name.isEmpty()) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Nama supplier wajib diisi");
        return name;
    }

    private void checkUniqueName(String name, Long exceptId) {
        if (supplierRepository.countOtherNames(name, exceptId) > 0) {
            throw new DuplicateDataException("Nama supplier sudah ada. Pilih supplier tersebut atau periksa daftar nonaktif.");
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
