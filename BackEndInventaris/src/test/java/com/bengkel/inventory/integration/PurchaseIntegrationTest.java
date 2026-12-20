package com.bengkel.inventory.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bengkel.inventory.BengkelInventoryApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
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
class PurchaseIntegrationTest {
    private static final String TEMPORARY_PASSWORD = "GantiPasswordSementara!2026";
    private static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(TEMPORARY_PASSWORD);
    private static final String JWT_SECRET = java.util.Base64.getEncoder().encodeToString(
            "purchase-test-jwt-secret-key-more-than-32-bytes".getBytes(StandardCharsets.UTF_8));

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.36")
            .withDatabaseName("bengkel_inventory").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.flyway.placeholders.admin-password-hash", () -> ADMIN_PASSWORD_HASH);
        registry.add("app.jwt.secret", () -> JWT_SECRET);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired private JdbcTemplate jdbc;
    @Autowired private MockMvc mvc;
    private String token;
    private Long supplierId;
    private Long productId;

    @BeforeEach
    void prepare() throws Exception {
        jdbc.update("DELETE FROM audit_logs WHERE entitas='purchases'");
        jdbc.update("DELETE FROM stock_movements");
        jdbc.update("DELETE FROM price_histories");
        jdbc.update("DELETE FROM purchase_details");
        jdbc.update("DELETE FROM purchases");
        jdbc.update("DELETE FROM products");
        jdbc.update("DELETE FROM suppliers");
        jdbc.update("DELETE FROM categories");
        jdbc.update("INSERT INTO categories(nama_kategori,status) VALUES ('Oli','ACTIVE')");
        Long categoryId = jdbc.queryForObject("SELECT id FROM categories WHERE nama_kategori='Oli'", Long.class);
        jdbc.update("INSERT INTO suppliers(nama_supplier,status) VALUES ('Supplier Aktif','ACTIVE')");
        supplierId = jdbc.queryForObject("SELECT id FROM suppliers WHERE nama_supplier='Supplier Aktif'", Long.class);
        jdbc.update("INSERT INTO products(kode_barang,nama_barang,category_id,satuan,harga_beli,harga_jual,stok,stok_minimum,status) "
                + "VALUES ('OLI-001','Oli Motor',?,'botol',100.00,150.00,5,2,'ACTIVE')", categoryId);
        productId = jdbc.queryForObject("SELECT id FROM products WHERE kode_barang='OLI-001'", Long.class);
        token = login();
    }

    @Test
    void create_purchaseIncreasesStockAndRecordsMovementAtLockedPrice() throws Exception {
        create(purchaseJson(item(productId, 3, "120.00"))).andExpect(status().isBadRequest());
        assertEquals(5, scalar("SELECT stok FROM products WHERE id=?", productId));
        String response = create(purchaseJson(item(productId, 3, "100.00"))).andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nomorTransaksi").value(org.hamcrest.Matchers.startsWith("PB-20261210-")))
                .andExpect(jsonPath("$.data.details[0].subtotal").value(300.00))
                .andExpect(jsonPath("$.data.total").value(300.00)).andReturn().getResponse().getContentAsString();
        Long purchaseId = json(response).path("data").path("id").asLong();
        assertEquals(8, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_movements WHERE product_id=? AND tipe='PURCHASE_IN' AND sumber_id=? AND jumlah=3 AND stok_sebelum=5 AND stok_sesudah=8", productId, purchaseId));
        assertEquals(0, scalar("SELECT COUNT(*) FROM price_histories WHERE product_id=? AND tipe_harga='BELI' AND sumber_id=? AND harga_lama=100 AND harga_baru=120", productId, purchaseId));
        assertEquals(0, decimal("SELECT harga_beli FROM products WHERE id=?", productId).compareTo(new BigDecimal("100.00")));
        assertEquals(1, scalar("SELECT COUNT(*) FROM audit_logs WHERE aksi='CREATE' AND entitas='purchases' AND entitas_id=?", purchaseId));
    }

    @Test
    void create_samePrice_doesNotRecordPriceHistory() throws Exception {
        String response = create(purchaseJson(item(productId, 2, "100.00"))).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long purchaseId = json(response).path("data").path("id").asLong();
        assertEquals(0, scalar("SELECT COUNT(*) FROM price_histories WHERE sumber_id=?", purchaseId));
        assertEquals(7, scalar("SELECT stok FROM products WHERE id=?", productId));
    }

    @Test
    void create_duplicateProduct_rejectsRequest() throws Exception {
        create(purchaseJson(item(productId, 1, "100.00"), item(productId, 2, "100.00")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TRANSACTION"));
    }

    @Test
    void create_inactiveSupplier_rejectsRequest() throws Exception {
        jdbc.update("UPDATE suppliers SET status='INACTIVE' WHERE id=?", supplierId);
        create(purchaseJson(item(productId, 1, "100.00")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TRANSACTION"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM purchases"));
    }

    @Test
    void create_inactiveProduct_rejectsRequest() throws Exception {
        jdbc.update("UPDATE products SET status='INACTIVE' WHERE id=?", productId);
        create(purchaseJson(item(productId, 1, "100.00")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TRANSACTION"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM purchases"));
    }

    @Test
    void create_invalidQuantity_rejectsRequest() throws Exception {
        create(purchaseJson(item(productId, 0, "100.00")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void create_secondItemStockOverflow_rollsBackWholePurchase() throws Exception {
        jdbc.update("INSERT INTO products(kode_barang,nama_barang,category_id,satuan,harga_beli,harga_jual,stok,stok_minimum,status) "
                + "VALUES ('OLI-MAX','Oli Maksimum', (SELECT id FROM categories WHERE nama_kategori='Oli'), 'botol', 100, 150, ?, 0, 'ACTIVE')",
                Integer.MAX_VALUE);
        Long maxProductId = jdbc.queryForObject("SELECT id FROM products WHERE kode_barang='OLI-MAX'", Long.class);
        create(purchaseJson(item(productId, 1, "100.00"), item(maxProductId, 1, "100.00")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_TRANSACTION"));
        assertEquals(5, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(0, scalar("SELECT COUNT(*) FROM purchases"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM purchase_details"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM stock_movements"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM price_histories"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM audit_logs WHERE entitas='purchases'"));
    }

    @Test
    void list_filtersBySupplierPeriodAndNumberAndDetailReturnsItems() throws Exception {
        String response = create(purchaseJson(item(productId, 1, "100.00"))).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = json(response).path("data").path("id").asLong();
        String number = json(response).path("data").path("nomorTransaksi").asText();
        mvc.perform(get("/api/purchases").header("Authorization", "Bearer " + token)
                        .param("supplierId", supplierId.toString()).param("startDate", "2026-12-10")
                        .param("endDate", "2026-12-10").param("keyword", number).param("page", "0").param("size", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].jumlahBarang").value(1));
        mvc.perform(get("/api/purchases/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.details[0].productId").value(productId));
    }

    private org.springframework.test.web.servlet.ResultActions create(String body) throws Exception {
        return mvc.perform(post("/api/purchases").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private String login() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json(body).path("data").path("accessToken").asText();
    }
    private String purchaseJson(String... items) {
        return "{\"supplierId\":" + supplierId + ",\"tanggal\":\"2026-12-10T09:58:00\",\"items\":[" + String.join(",", items) + "]}";
    }
    private String item(Long id, int quantity, String price) {
        return "{\"productId\":" + id + ",\"jumlah\":" + quantity + ",\"hargaBeli\":" + price + "}";
    }
    private int scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }
    private BigDecimal decimal(String sql, Object... args) { return jdbc.queryForObject(sql, BigDecimal.class, args); }
    private JsonNode json(String text) throws Exception { return JsonMapper.builder().build().readTree(text); }
}
