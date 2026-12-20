package com.bengkel.inventory.module.stock.service;

import com.bengkel.inventory.common.util.CsvField;
import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentCreateRequest;
import com.bengkel.inventory.module.stock.dto.StockAdjustmentResponse;
import com.bengkel.inventory.module.stock.dto.StockMovementResponse;
import com.bengkel.inventory.module.stock.entity.StockAdjustment;
import com.bengkel.inventory.module.stock.entity.StockMovement;
import com.bengkel.inventory.module.stock.mapper.StockMapper;
import com.bengkel.inventory.module.stock.repository.StockAdjustmentRepository;
import com.bengkel.inventory.module.stock.repository.StockAdjustmentSpecifications;
import com.bengkel.inventory.module.stock.repository.StockMovementRepository;
import com.bengkel.inventory.module.stock.repository.StockMovementSpecifications;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StockAdjustmentServiceImpl implements StockAdjustmentService {
    private static final Map<String, String> SORT_FIELDS = Map.of("tanggal", "tanggal");
    private final StockAdjustmentRepository adjustmentRepository;
    private final StockMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final StockService stockService;
    private final StockMapper mapper;
    private final AuditLogService auditLogService;
    private final CurrentUserProvider currentUserProvider;

    public StockAdjustmentServiceImpl(StockAdjustmentRepository adjustmentRepository,
            StockMovementRepository movementRepository, ProductRepository productRepository, StockService stockService,
            StockMapper mapper, AuditLogService auditLogService, CurrentUserProvider currentUserProvider) {
        this.adjustmentRepository = adjustmentRepository; this.movementRepository = movementRepository;
        this.productRepository = productRepository; this.stockService = stockService; this.mapper = mapper;
        this.auditLogService = auditLogService; this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StockAdjustmentResponse create(StockAdjustmentCreateRequest request) {
        Product product = productRepository.findByIdForUpdate(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        int systemStock = product.getStok();
        int physicalStock = request.stokFisik();
        if (physicalStock > systemStock) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Tambah stok melalui pembelian dari supplier.");
        }
        if (request.stokSistem() != null && request.stokSistem() != systemStock) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE, "Saldo stok berubah. Muat ulang sebelum opname.");
        }
        int difference = physicalStock - systemStock;
        User user = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now();
        StockAdjustment adjustment = adjustmentRepository.saveAndFlush(new StockAdjustment(product, systemStock,
                physicalStock, difference, request.alasan().trim(), now, user));
        stockService.adjust(product.getId(), physicalStock, adjustment.getId());
        auditLogService.record(AuditAction.STOCK_ADJUSTMENT, "stock_adjustments", adjustment.getId(),
                request.alasan().trim());
        return mapper.toResponse(adjustment);
    }

    @Override
    public PageResponse<StockAdjustmentResponse> findAdjustments(Long productId, LocalDate startDate,
            LocalDate endDate, int page, int size, String sort) {
        SortOrder order = validate(page, size, sort);
        validatePeriod(startDate, endDate);
        Page<StockAdjustment> result = adjustmentRepository.findAll(
                StockAdjustmentSpecifications.filter(productId, start(startDate), endExclusive(endDate)),
                PageRequest.of(page, size, Sort.by(order.direction(), order.property())));
        return new PageResponse<>(result.getContent().stream().map(mapper::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(), order.label());
    }

    @Override
    public PageResponse<StockMovementResponse> findMovements(Long productId, Long categoryId, MovementType type,
            LocalDate startDate, LocalDate endDate, int page, int size, String sort) {
        SortOrder order = validate(page, size, sort);
        validatePeriod(startDate, endDate);
        Page<StockMovement> result = movementRepository.findAll(StockMovementSpecifications.filter(productId,
                        categoryId, type, start(startDate), endExclusive(endDate)),
                PageRequest.of(page, size, Sort.by(order.direction(), order.property())));
        return new PageResponse<>(result.getContent().stream().map(mapper::toResponse).toList(), page, size,
                result.getTotalElements(), result.getTotalPages(), order.label());
    }

    @Override
    public String exportMovements(Long productId, Long categoryId, MovementType type, LocalDate startDate, LocalDate endDate) {
        validatePeriod(startDate,endDate);
        List<StockMovement> rows=movementRepository.findAll(
                StockMovementSpecifications.filter(productId,categoryId,type,start(startDate),endExclusive(endDate)),
                Sort.by(Sort.Direction.DESC,"tanggal"));
        StringBuilder csv=new StringBuilder("tanggal,kodeBarang,namaBarang,tipe,sumberId,jumlah,masuk,keluar,stokSebelum,stokSesudah,username\r\n");
        for (StockMovement movement : rows) {
            StockMovementResponse row = mapper.toResponse(movement);
            csv.append(row.tanggal()).append(',').append(CsvField.quote(row.kodeBarang())).append(',')
                    .append(CsvField.quote(row.namaBarang())).append(',').append(row.tipe()).append(',')
                    .append(row.sumberId() == null ? "" : row.sumberId()).append(',').append(row.jumlah()).append(',')
                    .append(row.masuk()).append(',').append(row.keluar()).append(',').append(row.stokSebelum()).append(',')
                    .append(row.stokSesudah()).append(',').append(CsvField.quote(row.username())).append("\r\n");
        }
        return csv.toString();
    }
    private SortOrder validate(int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Halaman tidak valid");
        String[] parts = (sort == null || sort.isBlank() ? "tanggal,desc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(parts[0]);
        if (property == null || parts.length > 2 || parts.length == 2
                && !parts[1].equalsIgnoreCase("asc") && !parts[1].equalsIgnoreCase("desc")) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan tanggal tidak valid");
        }
        Sort.Direction direction = parts.length == 2 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return new SortOrder(property, direction, parts[0] + "," + direction.name().toLowerCase(Locale.ROOT));
    }
    private void validatePeriod(LocalDate start, LocalDate end) {
        if (start != null && end != null && end.isBefore(start))
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Periode tanggal tidak valid");
    }
    private LocalDateTime start(LocalDate date) { return date == null ? null : date.atStartOfDay(); }
    private LocalDateTime endExclusive(LocalDate date) { return date == null ? null : date.plusDays(1).atStartOfDay(); }
    private record SortOrder(String property, Sort.Direction direction, String label) { }
}
