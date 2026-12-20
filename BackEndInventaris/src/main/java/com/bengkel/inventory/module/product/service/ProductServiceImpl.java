package com.bengkel.inventory.module.product.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.common.enums.PriceType;
import com.bengkel.inventory.module.pricehistory.service.PriceHistoryService;
import com.bengkel.inventory.common.enums.EntityStatus;
import com.bengkel.inventory.common.enums.TransactionStatus;
import com.bengkel.inventory.common.response.PageResponse;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.DuplicateDataException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.category.entity.Category;
import com.bengkel.inventory.module.category.repository.CategoryRepository;
import com.bengkel.inventory.module.product.dto.ProductCreateRequest;
import com.bengkel.inventory.module.product.dto.ProductResponse;
import com.bengkel.inventory.module.product.dto.ProductPricesRequest;
import com.bengkel.inventory.module.product.dto.ProductUpdateRequest;
import com.bengkel.inventory.module.product.entity.Product;
import com.bengkel.inventory.module.product.mapper.ProductMapper;
import com.bengkel.inventory.module.product.repository.ProductRepository;
import com.bengkel.inventory.module.product.repository.ProductSpecifications;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private static final Map<String, String> SORT_FIELDS = Map.ofEntries(
            Map.entry("id", "id"), Map.entry("kodeBarang", "kodeBarang"),
            Map.entry("namaBarang", "namaBarang"), Map.entry("namaKategori", "category.namaKategori"),
            Map.entry("satuan", "satuan"), Map.entry("hargaBeli", "hargaBeli"),
            Map.entry("hargaJual", "hargaJual"), Map.entry("stok", "stok"),
            Map.entry("stokMinimum", "stokMinimum"), Map.entry("status", "status"));

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final AuditLogService auditLogService;
    private final PriceHistoryService priceHistoryService;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository,
            ProductMapper productMapper, PriceHistoryService priceHistoryService, AuditLogService auditLogService) {
        this.priceHistoryService = priceHistoryService;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    public PageResponse<ProductResponse> findAll(String keyword, Long categoryId, Long supplierId,
            String stockStatus, EntityStatus status, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Parameter halaman tidak valid");
        }
        String[] sortParts = (sort == null || sort.isBlank() ? "namaBarang,asc" : sort).split(",", -1);
        String property = SORT_FIELDS.get(sortParts[0]);
        if (property == null || sortParts.length > 2 || (sortParts.length == 2
                && !sortParts[1].equalsIgnoreCase("asc") && !sortParts[1].equalsIgnoreCase("desc"))) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Pengurutan barang tidak valid");
        }
        Sort.Direction direction = sortParts.length == 2 && sortParts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<Product> result = productRepository.findAll(ProductSpecifications.filter(
                keyword, categoryId, supplierId, stockStatus, status),
                PageRequest.of(page, size, Sort.by(direction, property)));
        Map<Long, String> suppliers = latestSuppliers(result.getContent());
        List<ProductResponse> content = result.getContent().stream()
                .map(product -> productMapper.toResponse(product, suppliers.get(product.getId()))).toList();
        return new PageResponse<>(content, page, size, result.getTotalElements(), result.getTotalPages(),
                sortParts[0] + "," + direction.name().toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse create(ProductCreateRequest request) {
        String code = request.kodeBarang().trim();
        if (productRepository.existsByKodeBarangIgnoreCase(code)) {
            throw new DuplicateDataException("Kode barang sudah digunakan");
        }
        Category category = activeCategory(request.categoryId());
        if (request.hargaBeli().signum() <= 0 || request.hargaJual().compareTo(request.hargaBeli()) < 0) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Modal harus positif dan tidak melebihi harga eceran");
        }
        Product product = new Product(code, request.namaBarang().trim(), category,
                request.satuan().trim(), request.hargaBeli(), request.hargaJual(), request.stokMinimum());
        product = productRepository.save(product);
        auditLogService.record(AuditAction.CREATE, "products", product.getId(), "Barang dibuat: " + code
                + ", beli " + product.getHargaBeli() + ", jual " + product.getHargaJual());
        return productMapper.toResponse(product, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse approvePrices(Long id, ProductPricesRequest request) {
        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        BigDecimal regular = request.hargaJual();
        BigDecimal discount = request.hargaDiskon();
        if (regular.compareTo(product.getHargaBeli()) < 0 || request.diskonAktif() != (discount != null)
                || discount != null && discount.compareTo(regular) >= 0) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                    "Harga manual minimal sebesar modal. Diskon aktif harus lebih rendah dari harga manual.");
        }
        BigDecimal previous = product.effectivePrice();
        String before = "manual " + product.getHargaJual() + ", diskon " + product.getHargaDiskon();
        product.approvePrices(regular, discount);
        auditLogService.record(AuditAction.PRICE_CHANGE, "products", id,
                "Owner menyetujui " + before + " -> manual " + regular + ", diskon " + discount);
        priceHistoryService.recordIfChanged(product, PriceType.JUAL, previous, product.effectivePrice(), null);
        return productMapper.toResponse(product, latestSuppliers(List.of(product)).get(id));
    }

    @Override
    public ProductResponse findById(Long id) {
        Product product = findProduct(id);
        return productMapper.toResponse(product, latestSuppliers(List.of(product)).get(product.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse update(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        Category category = activeCategory(request.categoryId());
        if (product.getHargaBeli().compareTo(request.hargaBeli()) != 0
                || product.getHargaJual().compareTo(request.hargaJual()) != 0) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION,
                    "Harga terkunci. Gunakan barcode baru melalui pembelian.");
        }
        boolean detailsChanged = !product.getNamaBarang().equals(request.namaBarang().trim())
                || !Objects.equals(product.getCategory().getId(), category.getId())
                || !product.getSatuan().equals(request.satuan().trim())
                || product.getStokMinimum() != request.stokMinimum();

        product.update(request.namaBarang().trim(), category, request.satuan().trim(), request.stokMinimum());
        productRepository.save(product);
        if (detailsChanged) {
            auditLogService.record(AuditAction.UPDATE, "products", id, "Data barang diperbarui: " + product.getKodeBarang());
        }
        return productMapper.toResponse(product, latestSuppliers(List.of(product)).get(product.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductResponse changeStatus(Long id, EntityStatus status) {
        Product product = productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
        EntityStatus previousStatus = product.getStatus();
        if (previousStatus != status) {
            product.changeStatus(status);
            productRepository.save(product);
            auditLogService.record(AuditAction.STATUS_CHANGE, "products", id,
                    "Status barang diubah dari " + previousStatus + " menjadi " + status);
        }
        return productMapper.toResponse(product, latestSuppliers(List.of(product)).get(product.getId()));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan"));
    }

    private Category activeCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan"));
        if (category.getStatus() != EntityStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.INVALID_TRANSACTION, "Kategori yang dipilih sedang nonaktif");
        }
        return category;
    }

    private Map<Long, String> latestSuppliers(List<Product> products) {
        if (products.isEmpty()) return Map.of();
        List<Object[]> rows = productRepository.findLatestSuppliers(
                products.stream().map(Product::getId).toList(), TransactionStatus.COMPLETED);
        Map<Long, String> suppliers = new HashMap<>();
        rows.forEach(row -> suppliers.put((Long) row[0], (String) row[1]));
        return suppliers;
    }
}
