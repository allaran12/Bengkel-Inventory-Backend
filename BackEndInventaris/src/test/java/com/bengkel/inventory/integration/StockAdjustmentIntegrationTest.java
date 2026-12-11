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
import java.time.LocalDateTime;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = BengkelInventoryApplication.class)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
class StockAdjustmentIntegrationTest {
    private static final String TEMPORARY_PASSWORD = "GantiPasswordSementara!2026";
    private static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(TEMPORARY_PASSWORD);
    private static final String JWT_SECRET = java.util.Base64.getEncoder().encodeToString(
            "stock-adjustment-test-jwt-secret-more-than-32-bytes".getBytes(StandardCharsets.UTF_8));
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
    private Long categoryId;
    private Long productId;
    private String token;

    @BeforeEach void prepare() throws Exception {
        jdbc.update("DELETE FROM audit_logs WHERE entitas='stock_adjustments'");
        jdbc.update("DELETE FROM stock_adjustments");
        jdbc.update("DELETE FROM stock_movements");
        jdbc.update("DELETE FROM sale_details"); jdbc.update("DELETE FROM sales");
        jdbc.update("DELETE FROM purchase_details"); jdbc.update("DELETE FROM purchases");
        jdbc.update("DELETE FROM price_histories"); jdbc.update("DELETE FROM products");
        jdbc.update("DELETE FROM suppliers"); jdbc.update("DELETE FROM categories");
        jdbc.update("INSERT INTO categories(nama_kategori,status) VALUES ('Oli','ACTIVE')");
        categoryId = jdbc.queryForObject("SELECT id FROM categories WHERE nama_kategori='Oli'", Long.class);
        jdbc.update("INSERT INTO products(kode_barang,nama_barang,category_id,satuan,harga_beli,harga_jual,stok,stok_minimum,status) "
                + "VALUES ('OLI-001','Oli Motor',?,'botol',100.00,150.00,5,2,'ACTIVE')", categoryId);
        productId = jdbc.queryForObject("SELECT id FROM products WHERE kode_barang='OLI-001'", Long.class);
        token = login();
    }

    @Test void create_positiveDifference_setsPhysicalStockAndRecordsAdjustmentIn() throws Exception {
        String body = create(7, "Stok opname rutin").andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.stokSistem").value(5)).andExpect(jsonPath("$.data.stokFisik").value(7))
                .andExpect(jsonPath("$.data.selisih").value(2)).andReturn().getResponse().getContentAsString();
        Long adjustmentId = json(body).path("data").path("id").asLong();
        assertEquals(7, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_adjustments WHERE id=? AND stok_sistem=5 AND stok_fisik=7 AND selisih=2", adjustmentId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_movements WHERE tipe='ADJUSTMENT_IN' AND sumber_id=? AND jumlah=2 AND stok_sebelum=5 AND stok_sesudah=7", adjustmentId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM audit_logs WHERE aksi='STOCK_ADJUSTMENT' AND entitas='stock_adjustments' AND entitas_id=?", adjustmentId));
    }

    @Test void create_negativeDifference_recordsAdjustmentOut() throws Exception {
        String body = create(3, "Barang rusak").andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.selisih").value(-2)).andReturn().getResponse().getContentAsString();
        Long adjustmentId = json(body).path("data").path("id").asLong();
        assertEquals(3, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_movements WHERE tipe='ADJUSTMENT_OUT' AND sumber_id=? AND jumlah=2 AND stok_sebelum=5 AND stok_sesudah=3", adjustmentId));
    }

    @Test void create_zeroDifference_savesInspectionWithoutMovement() throws Exception {
        String body = create(5, "Stok opname rutin").andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.selisih").value(0)).andReturn().getResponse().getContentAsString();
        Long adjustmentId = json(body).path("data").path("id").asLong();
        assertEquals(5, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(1, scalar("SELECT COUNT(*) FROM stock_adjustments WHERE id=?", adjustmentId));
        assertEquals(0, scalar("SELECT COUNT(*) FROM stock_movements WHERE sumber_id=?", adjustmentId));
    }

    @Test void create_blankReason_returns400() throws Exception {
        create(4, "  ").andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        assertEquals(0, scalar("SELECT COUNT(*) FROM stock_adjustments"));
    }

    @Test void create_negativePhysicalStock_returns400() throws Exception {
        mvc.perform(post("/api/stock-adjustments").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"stokFisik\":-1,\"alasan\":\"Rusak\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        assertEquals(5, scalar("SELECT stok FROM products WHERE id=?", productId));
        assertEquals(0, scalar("SELECT COUNT(*) FROM stock_adjustments"));
    }

    @Test void listAdjustmentsAndMovements_supportFiltersAndPagination() throws Exception {
        String body = create(7, "Stok opname rutin").andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String adjustmentDate = LocalDateTime.parse(json(body).path("data").path("tanggal").asText())
                .toLocalDate().toString();
        mvc.perform(get("/api/stock-adjustments").header("Authorization", "Bearer " + token)
                        .param("productId", productId.toString()).param("startDate", adjustmentDate)
                        .param("endDate", adjustmentDate).param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].alasan").value("Stok opname rutin"));
        mvc.perform(get("/api/stock-movements").header("Authorization", "Bearer " + token)
                        .param("productId", productId.toString()).param("categoryId", categoryId.toString())
                        .param("tipe", "ADJUSTMENT_IN").param("sort", "tanggal,desc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].masuk").value(2))
                .andExpect(jsonPath("$.data.content[0].keluar").value(0));
    }

    private org.springframework.test.web.servlet.ResultActions create(int physicalStock, String reason) throws Exception {
        return mvc.perform(post("/api/stock-adjustments").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"productId\":" + productId
                        + ",\"stokFisik\":" + physicalStock + ",\"alasan\":\"" + reason + "\"}"));
    }
    private String login() throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json(body).path("data").path("accessToken").asText();
    }
    private int scalar(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }
    private JsonNode json(String value) throws Exception { return JsonMapper.builder().build().readTree(value); }
}
