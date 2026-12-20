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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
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
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.containers.MySQLContainer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootTest(classes = BengkelInventoryApplication.class)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
class SaleIntegrationTest {
    private static final String TEMPORARY_PASSWORD = "GantiPasswordSementara!2026";
    private static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(TEMPORARY_PASSWORD);
    private static final String JWT_SECRET = java.util.Base64.getEncoder().encodeToString(
            "sales-test-jwt-secret-key-long-enough-for-hmac-sha256".getBytes(StandardCharsets.UTF_8));
    @Container static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.36")
            .withDatabaseName("bengkel_inventory").withUsername("test").withPassword("test");
    @DynamicPropertySource static void properties(DynamicPropertyRegistry registry) {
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
    private Long productId;

    @BeforeEach void prepare() throws Exception {
        jdbc.update("DELETE FROM audit_logs WHERE entitas='sales'");
        jdbc.update("DELETE FROM stock_movements");
        jdbc.update("DELETE FROM sale_details");
        jdbc.update("DELETE FROM sales");
        jdbc.update("DELETE FROM price_histories");
        jdbc.update("DELETE FROM purchase_details");
        jdbc.update("DELETE FROM purchases");
        jdbc.update("DELETE FROM products");
        jdbc.update("DELETE FROM suppliers");
        jdbc.update("DELETE FROM categories");
        jdbc.update("INSERT INTO categories(nama_kategori,status) VALUES ('Oli','ACTIVE')");
        Long categoryId = jdbc.queryForObject("SELECT id FROM categories WHERE nama_kategori='Oli'", Long.class);
        jdbc.update("INSERT INTO products(kode_barang,nama_barang,category_id,satuan,harga_beli,harga_jual,stok,stok_minimum,status) "
                + "VALUES ('OLI-001','Oli Motor',?,'botol',100.00,150.00,5,1,'ACTIVE')", categoryId);
        productId = jdbc.queryForObject("SELECT id FROM products WHERE kode_barang='OLI-001'", Long.class);
        token = login();
    }

    @Test void createDecreasesStockAndPersistsCostSnapshotAndProfit() throws Exception {
        String body = create(saleJson(2)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nomorTransaksi").value(org.hamcrest.Matchers.startsWith("PJ-" + java.time.LocalDate.now(java.time.ZoneId.of("Asia/Jakarta")).format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE))))
                .andExpect(jsonPath("$.data.total").value(300.00))
                .andExpect(jsonPath("$.data.totalModal").value(200.00))
                .andExpect(jsonPath("$.data.totalKeuntungan").value(100.00))
                .andExpect(jsonPath("$.data.details[0].hargaModal").value(100.00))
                .andReturn().getResponse().getContentAsString();
        Long saleId = json(body).path("data").path("id").asLong();
        assertEquals(3, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_movements WHERE product_id=? AND tipe='SALE_OUT' AND sumber_id=? AND jumlah=2 AND stok_sebelum=5 AND stok_sesudah=3", productId, saleId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM sale_details WHERE sale_id=? AND harga_modal=100 AND keuntungan=100", saleId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM audit_logs WHERE aksi='CREATE' AND entitas='sales' AND entitas_id=?", saleId));
    }

    @Test void createWhenQuantityExceedsStockRollsBackAllRows() throws Exception {
        create(saleJson(6)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.message").value("Stok Oli Motor tidak mencukupi. Tersedia 5, diminta 6"));
        assertEquals(5, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(0, scalar("SELECT COUNT(*) FROM sales"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM sale_details"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM stock_movements"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM audit_logs WHERE entitas='sales'"));
    }

    @Test void concurrentSalesCannotOversellStock() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            CompletableFuture<Integer> first = CompletableFuture.supplyAsync(() -> performSale(4, ready, start), executor);
            CompletableFuture<Integer> second = CompletableFuture.supplyAsync(() -> performSale(4, ready, start), executor);
            ready.await();
            start.countDown();
            int firstStatus = first.join();
            int secondStatus = second.join();
            assertEquals(1, (firstStatus == 201 ? 1 : 0) + (secondStatus == 201 ? 1 : 0));
            assertEquals(1, (firstStatus == 400 ? 1 : 0) + (secondStatus == 400 ? 1 : 0));
            assertEquals(1, scalar("SELECT stok FROM products WHERE id=?", productId));
            assertEquals(1, scalar("SELECT COUNT(*) FROM sales"));
        } finally {
            executor.shutdownNow();
        }
    }

    @Test void listAndDetailReturnSales() throws Exception {
        String body = create(saleJson(1)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Long saleId = json(body).path("data").path("id").asLong();
        mvc.perform(get("/api/sales").header("Authorization", "Bearer " + token)
                        .param("keyword", "PJ-"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1));
        mvc.perform(get("/api/sales/{id}", saleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.details[0].productId").value(productId));
    }

    private int performSale(int quantity, CountDownLatch ready, CountDownLatch start) {
        try {
            ready.countDown();
            start.await();
            return create(saleJson(quantity)).andReturn().getResponse().getStatus();
        }
        catch (Exception exception) { throw new IllegalStateException(exception); }
    }
    private org.springframework.test.web.servlet.ResultActions create(String body) throws Exception {
        return mvc.perform(post("/api/sales").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private String login() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json(body).path("data").path("accessToken").asText();
    }
    private String saleJson(int quantity) {
        return "{\"tanggal\":\"2026-12-11T10:00:00\",\"items\":[{\"productId\":" + productId
                + ",\"jumlah\":" + quantity + ",\"hargaJual\":150.00}]}";
    }
    private int scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }
    private JsonNode json(String value) throws Exception { return JsonMapper.builder().build().readTree(value); }
}
