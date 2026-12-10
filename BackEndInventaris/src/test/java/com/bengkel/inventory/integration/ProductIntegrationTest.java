package com.bengkel.inventory.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bengkel.inventory.BengkelInventoryApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest(classes = BengkelInventoryApplication.class)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
class ProductIntegrationTest {

    private static final String TEMPORARY_PASSWORD = "GantiPasswordSementara!2026";
    private static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(TEMPORARY_PASSWORD);
    private static final String JWT_SECRET = java.util.Base64.getEncoder().encodeToString(
            "integration-test-jwt-secret-with-more-than-32-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.36")
            .withDatabaseName("bengkel_inventory").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.flyway.placeholders.admin-password-hash", () -> ADMIN_PASSWORD_HASH);
        registry.add("app.jwt.secret", () -> JWT_SECRET);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private MockMvc mockMvc;
    private String token;
    private Long categoryId;

    @BeforeEach
    void prepare() throws Exception {
        jdbcTemplate.update("DELETE FROM audit_logs WHERE entitas = 'products'");
        jdbcTemplate.update("DELETE FROM price_histories");
        jdbcTemplate.update("DELETE FROM purchase_details");
        jdbcTemplate.update("DELETE FROM purchases");
        jdbcTemplate.update("DELETE FROM products");
        jdbcTemplate.update("DELETE FROM categories");
        jdbcTemplate.update("INSERT INTO categories(nama_kategori, status) VALUES ('Oli', 'ACTIVE')");
        categoryId = jdbcTemplate.queryForObject("SELECT id FROM categories WHERE nama_kategori = 'Oli'", Long.class);
        token = loginAndGetToken();
    }

    @Test
    void productsCreateSearchAndDetailReturnDerivedFields() throws Exception {
        String body = createProduct("OLI-001", "Oli Motor", "50000.00", "65000.00", 5);
        Long productId = read(body).path("data").path("id").asLong();

        mockMvc.perform(get("/api/products").header("Authorization", "Bearer " + token)
                        .param("keyword", "oli-0").param("categoryId", categoryId.toString())
                        .param("stockStatus", "OUT").param("sort", "kodeBarang,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(productId))
                .andExpect(jsonPath("$.data.content[0].stok").value(0))
                .andExpect(jsonPath("$.data.content[0].lowStock").value(true))
                .andExpect(jsonPath("$.data.content[0].namaSupplierTerakhir").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.data.sort").value("kodeBarang,asc"));

        mockMvc.perform(get("/api/products/{id}", productId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.namaBarang").value("Oli Motor"));
    }

    @Test
    void create_duplicateCode_returnsConflict() throws Exception {
        mockMvc.perform(post("/api/products").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("OLI-001", 0)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/products").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("oli-001", 0)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_DATA"));
    }

    @Test
    void create_inactiveCategory_returnsBadRequest() throws Exception {
        jdbcTemplate.update("UPDATE categories SET status = 'INACTIVE' WHERE id = ?", categoryId);
        mockMvc.perform(post("/api/products").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(productJson("OLI-001", 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_TRANSACTION"));
    }

    @Test
    void update_ignoresStockAndRecordsHistoryOnlyWhenPriceChanges() throws Exception {
        String body = createProduct("OLI-001", "Oli Motor", "50000.00", "65000.00", 5);
        Long productId = read(body).path("data").path("id").asLong();
        String unchanged = "{\"namaBarang\":\"Oli Motor\",\"categoryId\":" + categoryId
                + ",\"satuan\":\"botol\",\"hargaBeli\":50000,\"hargaJual\":65000,\"stokMinimum\":5,\"stok\":99}";
        mockMvc.perform(put("/api/products/{id}", productId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(unchanged))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.stok").value(0));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM price_histories", Integer.class));

        String changed = "{\"namaBarang\":\"Oli Motor\",\"categoryId\":" + categoryId
                + ",\"satuan\":\"botol\",\"hargaBeli\":52000,\"hargaJual\":68000,\"stokMinimum\":5,\"stok\":99}";
        mockMvc.perform(put("/api/products/{id}", productId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(changed))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.stok").value(0));
        assertEquals(2, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM price_histories", Integer.class));
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM price_histories WHERE sumber_id IS NOT NULL", Integer.class));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE aksi='PRICE_CHANGE' AND entitas='products'", Integer.class));
    }

    @Test
    void statusPatch_deactivatesProductAndAuditsChange() throws Exception {
        Long productId = read(createProduct("OLI-001", "Oli Motor", "50000.00", "65000.00", 5))
                .path("data").path("id").asLong();
        mockMvc.perform(patch("/api/products/{id}/status", productId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"INACTIVE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE aksi='STATUS_CHANGE' AND entitas='products'", Integer.class) > 0);
    }

    @Test
    void supplierFilterAndResponseUseLatestCompletedPurchase() throws Exception {
        Long productId = read(createProduct("OLI-001", "Oli Motor", "50000.00", "65000.00", 5))
                .path("data").path("id").asLong();
        jdbcTemplate.update("INSERT INTO suppliers(nama_supplier, status) VALUES ('Supplier Lama', 'ACTIVE')");
        Long oldSupplierId = jdbcTemplate.queryForObject(
                "SELECT id FROM suppliers WHERE nama_supplier = 'Supplier Lama'", Long.class);
        jdbcTemplate.update("INSERT INTO suppliers(nama_supplier, status) VALUES ('Supplier Terbaru', 'ACTIVE')");
        Long latestSupplierId = jdbcTemplate.queryForObject(
                "SELECT id FROM suppliers WHERE nama_supplier = 'Supplier Terbaru'", Long.class);
        jdbcTemplate.update("INSERT INTO purchases(nomor_transaksi, tanggal, supplier_id, total, status, created_by) "
                + "VALUES ('PB-20250101-000001', '2025-01-01 10:00:00', ?, 50000, 'COMPLETED', 1)", oldSupplierId);
        jdbcTemplate.update("INSERT INTO purchases(nomor_transaksi, tanggal, supplier_id, total, status, created_by) "
                + "VALUES ('PB-20260101-000002', '2026-01-01 10:00:00', ?, 52000, 'COMPLETED', 1)", latestSupplierId);
        Long oldPurchaseId = jdbcTemplate.queryForObject(
                "SELECT id FROM purchases WHERE nomor_transaksi = 'PB-20250101-000001'", Long.class);
        Long latestPurchaseId = jdbcTemplate.queryForObject(
                "SELECT id FROM purchases WHERE nomor_transaksi = 'PB-20260101-000002'", Long.class);
        jdbcTemplate.update("INSERT INTO purchase_details(purchase_id, product_id, jumlah, harga_beli, subtotal) "
                + "VALUES (?, ?, 1, 50000, 50000)", oldPurchaseId, productId);
        jdbcTemplate.update("INSERT INTO purchase_details(purchase_id, product_id, jumlah, harga_beli, subtotal) "
                + "VALUES (?, ?, 1, 52000, 52000)", latestPurchaseId, productId);

        mockMvc.perform(get("/api/products").header("Authorization", "Bearer " + token)
                        .param("supplierId", latestSupplierId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].namaSupplierTerakhir").value("Supplier Terbaru"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
        mockMvc.perform(get("/api/products").header("Authorization", "Bearer " + token)
                        .param("supplierId", oldSupplierId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    private String createProduct(String code, String name, String buy, String sell, int min) throws Exception {
        return mockMvc.perform(post("/api/products").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kodeBarang\":\"" + code + "\",\"namaBarang\":\"" + name
                                + "\",\"categoryId\":" + categoryId + ",\"satuan\":\"botol\",\"hargaBeli\":"
                                + buy + ",\"hargaJual\":" + sell + ",\"stokMinimum\":" + min + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    }

    private String productJson(String code, int stockMinimum) {
        return "{\"kodeBarang\":\"" + code + "\",\"namaBarang\":\"Oli Motor\",\"categoryId\":" + categoryId
                + ",\"satuan\":\"botol\",\"hargaBeli\":50000,\"hargaJual\":65000,\"stokMinimum\":" + stockMinimum + "}";
    }

    private String loginAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return read(response).path("data").path("accessToken").asText();
    }

    private JsonNode read(String json) throws Exception {
        return JsonMapper.builder().build().readTree(json);
    }
}
