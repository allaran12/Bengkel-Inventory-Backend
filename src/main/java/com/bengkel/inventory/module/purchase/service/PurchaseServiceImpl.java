package com.bengkel.inventory.module.purchase.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.common.util.MoneyUtil;
import com.bengkel.inventory.common.util.TransactionNumberGenerator;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.pricehistory.service.PriceHistoryService;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.purchase.dto.PurchaseCreateRequest;
import com.bengkel.inventory.module.purchase.dto.PurchaseDetailResponse;
import com.bengkel.inventory.module.purchase.dto.PurchaseResponse;
import com.bengkel.inventory.module.purchase.entity.Purchase;
import com.bengkel.inventory.module.purchase.mapper.PurchaseMapper;
import com.bengkel.inventory.module.purchase.repository.PurchaseRepository;
import com.bengkel.inventory.module.purchase.repository.PurchaseSpecifications;
import com.bengkel.inventory.module.purchase.validator.PurchaseValidator;
import com.bengkel.inventory.module.stock.service.StockService;
import com.bengkel.inventory.module.supplier.entity.Supplier;
import com.bengkel.inventory.module.supplier.repository.SupplierRepository;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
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
public class PurchaseServiceImpl implements PurchaseService {
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "tanggal", "tanggal", "nomorTransaksi", "nomorTransaksi", "total", "total", "namaSupplier", "supplier.namaSupplier");
    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final PurchaseMapper purchaseMapper;
    private final PurchaseValidator purchaseValidator;
    private final StockService stockService;
    private final PriceHistoryService priceHistoryService;
    private final AuditLogService auditLogService;
    private final CurrentUserProvider currentUserProvider;

    public PurchaseServiceImpl(PurchaseRepository purchaseRepository, SupplierRepository supplierRepository,
            ProductRepository productRepository, PurchaseMapper purchaseMapper, PurchaseValidator purchaseValidator,
            StockService stockService, PriceHistoryService priceHistoryService, AuditLogService auditLogService,
            CurrentUserProvider currentUserProvider) {
        this.purchaseRepository = purchaseRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.purchaseMapper = purchaseMapper;
        this.purchaseValidator = purchaseValidator;
        this.stockService = stockService;
        this.priceHistoryService = priceHistoryService;
        this.auditLogService = auditLogService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public PageResponse<PurchaseResponse> findAll(String keyword, Long supplierId, LocalDate startDate,
            LocalDate endDate, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100 || startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Filter periode atau halaman tidak valid");
        }
        String[] parts = (sort == null || sort.isBlank() ? "tanggal,desc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(parts[0]);
        if (property == null || parts.length > 2 || parts.length == 2
                && !parts[1].equalsIgnoreCase("asc") && !parts[1].equalsIgnoreCase("desc")) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan pembelian tidak valid");
        }
        Sort.Direction direction = parts.length == 2 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        LocalDateTime start = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime end = endDate == null ? null : endDate.plusDays(1).atStartOfDay();
        Page<Purchase> result = purchaseRepository.findAll(
                PurchaseSpecifications.filter(keyword, supplierId, start, end),
                PageRequest.of(page, size, Sort.by(direction, property)));
        List<Long> ids = result.getContent().stream().map(Purchase::getId).toList();
        Map<Long, Integer> counts = new HashMap<>();
        if (!ids.isEmpty()) purchaseRepository.countDetailsByPurchaseIds(ids)
                .forEach(row -> counts.put((Long) row[0], ((Long) row[1]).intValue()));
        List<PurchaseResponse> content = result.getContent().stream()
                .map(purchase -> purchaseMapper.toResponse(purchase, counts.getOrDefault(purchase.getId(), 0))).toList();
        return new PageResponse<>(content, page, size, result.getTotalElements(), result.getTotalPages(),
                parts[0] + "," + direction.name().toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseDetailResponse create(PurchaseCreateRequest request) {
        purchaseValidator.validate(request);
        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier tidak ditemukan"));
        if (supplier.getStatus() != EntityStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Supplier sedang nonaktif");
        }
        List<Long> ids = request.items().stream().map(item -> item.productId()).distinct().sorted().toList();
        List<Product> lockedProducts = productRepository.findAllByIdForUpdate(ids);
        Map<Long, Product> products = new HashMap<>();
        lockedProducts.forEach(product -> products.put(product.getId(), product));
        if (products.size() != ids.size()) throw new ResourceNotFoundException("Salah satu barang tidak ditemukan");
        for (Long id : ids) {
            if (products.get(id).getStatus() != EntityStatus.ACTIVE) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Barang nonaktif tidak dapat dibeli");
            }
        }

        User user = currentUserProvider.getCurrentUser();
        Purchase purchase = new Purchase(supplier, request.tanggal(), user);
        for (var item : request.items()) {
            BigDecimal price = MoneyUtil.normalize(item.hargaBeli());
            purchase.addDetail(products.get(item.productId()), item.jumlah(), price,
                    MoneyUtil.multiply(price, item.jumlah()));
        }
        purchase.recalculateTotal();
        purchaseRepository.saveAndFlush(purchase);
        purchase.setNomorTransaksi(TransactionNumberGenerator.purchase(request.tanggal().toLocalDate(), purchase.getId()));
        purchaseRepository.saveAndFlush(purchase);

        for (var item : request.items()) {
            Product product = products.get(item.productId());
            BigDecimal previousPrice = product.getHargaBeli();
            BigDecimal newPrice = MoneyUtil.normalize(item.hargaBeli());
            stockService.increase(product.getId(), item.jumlah(), MovementType.PURCHASE_IN, purchase.getId());
            if (priceHistoryService.recordIfChanged(product, PriceType.BELI, previousPrice, newPrice, purchase.getId())) {
                product.updateHargaBeli(newPrice);
            }
        }
        auditLogService.record(AuditAction.CREATE, "purchases", purchase.getId(), purchase.getNomorTransaksi());
        return purchaseMapper.toDetailResponse(purchase);
    }

    @Override
    public PurchaseDetailResponse findById(Long id) {
        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pembelian tidak ditemukan"));
        return purchaseMapper.toDetailResponse(purchase);
    }
}
