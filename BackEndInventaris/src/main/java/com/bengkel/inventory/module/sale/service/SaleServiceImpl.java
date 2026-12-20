package com.bengkel.inventory.module.sale.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.MovementType;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.common.util.MoneyUtil;
import com.bengkel.inventory.common.util.TransactionNumberGenerator;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.exception.InsufficientStockException;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.sale.dto.SaleCreateRequest;
import com.bengkel.inventory.module.sale.dto.SaleDetailResponse;
import com.bengkel.inventory.module.sale.dto.SaleResponse;
import com.bengkel.inventory.module.sale.entity.Sale;
import com.bengkel.inventory.module.sale.entity.SaleDetail;
import com.bengkel.inventory.module.sale.mapper.SaleMapper;
import com.bengkel.inventory.module.sale.repository.SaleRepository;
import com.bengkel.inventory.module.sale.repository.SaleSpecifications;
import com.bengkel.inventory.module.sale.validator.SaleValidator;
import com.bengkel.inventory.module.stock.service.StockService;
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
public class SaleServiceImpl implements SaleService {
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "tanggal", "tanggal", "nomorTransaksi", "nomorTransaksi", "total", "total",
            "totalModal", "totalModal", "totalKeuntungan", "totalKeuntungan");
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final SaleMapper saleMapper;
    private final SaleValidator saleValidator;
    private final StockService stockService;
    private final AuditLogService auditLogService;
    private final CurrentUserProvider currentUserProvider;

    public SaleServiceImpl(SaleRepository saleRepository, ProductRepository productRepository, SaleMapper saleMapper,
            SaleValidator saleValidator, StockService stockService, AuditLogService auditLogService,
            CurrentUserProvider currentUserProvider) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.saleMapper = saleMapper;
        this.saleValidator = saleValidator;
        this.stockService = stockService;
        this.auditLogService = auditLogService;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public PageResponse<SaleResponse> findAll(String keyword, LocalDate startDate, LocalDate endDate,
            int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100 || startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Filter periode atau halaman tidak valid");
        }
        String[] parts = (sort == null || sort.isBlank() ? "tanggal,desc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(parts[0]);
        if (property == null || parts.length > 2 || parts.length == 2
                && !parts[1].equalsIgnoreCase("asc") && !parts[1].equalsIgnoreCase("desc")) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan penjualan tidak valid");
        }
        Sort.Direction direction = parts.length == 2 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        LocalDateTime start = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime end = endDate == null ? null : endDate.plusDays(1).atStartOfDay();
        Page<Sale> result = saleRepository.findAll(SaleSpecifications.filter(keyword, start, end),
                PageRequest.of(page, size, Sort.by(direction, property)));
        List<Long> ids = result.getContent().stream().map(Sale::getId).toList();
        Map<Long, Integer> counts = new HashMap<>();
        if (!ids.isEmpty()) saleRepository.countDetailsBySaleIds(ids)
                .forEach(row -> counts.put((Long) row[0], ((Long) row[1]).intValue()));
        List<SaleResponse> content = result.getContent().stream()
                .map(sale -> saleMapper.toResponse(sale, counts.getOrDefault(sale.getId(), 0))).toList();
        return new PageResponse<>(content, page, size, result.getTotalElements(), result.getTotalPages(),
                parts[0] + "," + direction.name().toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaleDetailResponse create(SaleCreateRequest request) {
        saleValidator.validate(request);
        if (request.referensi() != null && saleRepository.existsByReferensi(request.referensi())) {
            throw new DuplicateDataException(
                    "Formulir ini sudah tersimpan. Periksa daftar transaksi.");
        }
        List<Long> ids = request.items().stream().map(item -> item.productId()).distinct().sorted().toList();
        List<Product> locked = productRepository.findAllByIdForUpdate(ids);
        Map<Long, Product> products = new HashMap<>();
        locked.forEach(product -> products.put(product.getId(), product));
        if (products.size() != ids.size()) throw new ResourceNotFoundException("Salah satu barang tidak ditemukan");
        for (Long id : ids) {
            Product product = products.get(id);
            if (product.getStatus() != EntityStatus.ACTIVE) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Barang nonaktif tidak dapat dijual");
            }
        }
        for (var item : request.items()) {
            Product product = products.get(item.productId());
            if (product.getStok() < item.jumlah()) {
                throw new InsufficientStockException(product.getNamaBarang(), product.getStok(), item.jumlah());
            }
        }

        User user = currentUserProvider.getCurrentUser();
        LocalDateTime now = LocalDateTime.now(java.time.ZoneId.of("Asia/Jakarta")).withNano(0);
        Sale sale = new Sale(now, user, request.referensi());
        for (var item : request.items()) {
            Product product = products.get(item.productId());
            if (!product.isHargaDisetujui()) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Harga barang belum disetujui Owner.");
            }
            BigDecimal sellPrice = product.effectivePrice();
            if (sellPrice.signum() <= 0 || sellPrice.compareTo(item.hargaJual()) != 0) {
                throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                        "Harga jual tidak sesuai tarif untuk jumlah ini. Muat ulang barang.");
            }
            BigDecimal costPrice = MoneyUtil.normalize(product.getHargaBeli());
            BigDecimal subtotal = MoneyUtil.multiply(sellPrice, item.jumlah());
            BigDecimal profit = subtotal.subtract(product.costOf(item.jumlah()));
            sale.addDetail(new SaleDetail(sale, product, item.jumlah(), sellPrice, costPrice, subtotal, profit));
        }
        sale.recalculateTotals();
        MoneyUtil.checkLimit(sale.getTotal());
        MoneyUtil.checkLimit(sale.getTotalModal());
        saleRepository.saveAndFlush(sale);
        sale.setNomorTransaksi(TransactionNumberGenerator.sale(now.toLocalDate(), sale.getId()));
        saleRepository.saveAndFlush(sale);
        for (var item : request.items()) {
            stockService.decrease(item.productId(), item.jumlah(), MovementType.SALE_OUT, sale.getId());
        }
        auditLogService.record(AuditAction.CREATE, "sales", sale.getId(), sale.getNomorTransaksi());
        return saleMapper.toDetailResponse(sale);
    }

    @Override
    public SaleDetailResponse findById(Long id) {
        Sale sale = saleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Penjualan tidak ditemukan"));
        return saleMapper.toDetailResponse(sale);
    }
}
