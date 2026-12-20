package com.bengkel.inventory.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bengkel.inventory.BengkelInventoryApplication;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = BengkelInventoryApplication.class)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
class ReportIntegrationTest {
    private static final String PASSWORD="GantiPasswordSementara!2026";
    private static final String HASH=new BCryptPasswordEncoder().encode(PASSWORD);
    private static final String SECRET=java.util.Base64.getEncoder().encodeToString("report-tests-jwt-secret-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));
    @Container static final MySQLContainer<?> MYSQL=new MySQLContainer<>("mysql:8.0.36").withDatabaseName("bengkel_inventory").withUsername("test").withPassword("test");
    @DynamicPropertySource static void properties(DynamicPropertyRegistry r){r.add("spring.datasource.url",MYSQL::getJdbcUrl);r.add("spring.datasource.username",MYSQL::getUsername);r.add("spring.datasource.password",MYSQL::getPassword);r.add("spring.flyway.placeholders.admin-password-hash",()->HASH);r.add("app.jwt.secret",()->SECRET);r.add("spring.jpa.hibernate.ddl-auto",()->"validate");}
    @Autowired JdbcTemplate jdbc; @Autowired MockMvc mvc; private String token;

    @BeforeEach void prepare() throws Exception {
        jdbc.update("DELETE FROM audit_logs");jdbc.update("DELETE FROM stock_movements");jdbc.update("DELETE FROM stock_adjustments");jdbc.update("DELETE FROM price_histories");jdbc.update("DELETE FROM sale_details");jdbc.update("DELETE FROM sales");jdbc.update("DELETE FROM purchase_details");jdbc.update("DELETE FROM purchases");jdbc.update("DELETE FROM products");jdbc.update("DELETE FROM suppliers");jdbc.update("DELETE FROM categories");
        jdbc.update("INSERT INTO categories(nama_kategori,status) VALUES ('Oli','ACTIVE')");Long category=jdbc.queryForObject("SELECT id FROM categories WHERE nama_kategori='Oli'",Long.class);
        jdbc.update("INSERT INTO suppliers(nama_supplier,status) VALUES ('Supplier A','ACTIVE')");Long supplier=jdbc.queryForObject("SELECT id FROM suppliers WHERE nama_supplier='Supplier A'",Long.class);
        jdbc.update("INSERT INTO products(kode_barang,nama_barang,category_id,satuan,harga_beli,harga_jual,stok,stok_minimum,status) VALUES ('OLI-1','Oli 1L',?,'botol',100,150,2,2,'ACTIVE')",category);
        Long product=jdbc.queryForObject("SELECT id FROM products WHERE kode_barang='OLI-1'",Long.class);
        jdbc.update("INSERT INTO purchases(nomor_transaksi,tanggal,supplier_id,total,status,created_by) VALUES ('PB-20261211-000001','2026-12-11 10:00:00',?,100,'COMPLETED',1)",supplier);
        Long purchase=jdbc.queryForObject("SELECT id FROM purchases WHERE nomor_transaksi='PB-20261211-000001'",Long.class);
        jdbc.update("INSERT INTO purchase_details(purchase_id,product_id,jumlah,harga_beli,subtotal) VALUES (?,?,1,100,100)",purchase,product);
        jdbc.update("INSERT INTO sales(nomor_transaksi,tanggal,total,total_modal,total_keuntungan,status,created_by) VALUES ('PJ-20261211-000001','2026-12-11 11:00:00',150,100,50,'COMPLETED',1)");
        Long sale=jdbc.queryForObject("SELECT id FROM sales WHERE nomor_transaksi='PJ-20261211-000001'",Long.class);
        jdbc.update("INSERT INTO sale_details(sale_id,product_id,jumlah,harga_jual,harga_modal,subtotal,keuntungan,total_modal) VALUES (?,?,1,150,100,150,50,100)",sale,product);
        jdbc.update("INSERT INTO price_histories(product_id,tipe_harga,harga_lama,harga_baru,sumber_id,tanggal) VALUES (?,'BELI',90,100,?,'2026-12-11 10:00:00')",product,purchase);
        token=login();
    }

    @Test void stockReport_filtersAndPaginates() throws Exception {
        mvc.perform(get("/api/reports/stock").header("Authorization","Bearer "+token).param("stockStatus","LOW").param("sort","stok,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1)).andExpect(jsonPath("$.data.content[0].stockStatus").value("LOW"));
    }
    @Test void salesAndProfitReportsUseStoredSnapshotTotals() throws Exception {
        mvc.perform(get("/api/reports/sales").header("Authorization","Bearer "+token).param("startDate","2026-12-11").param("endDate","2026-12-11"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].total").value(150.0));
        mvc.perform(get("/api/reports/profit").header("Authorization","Bearer "+token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].totalKeuntungan").value(50.0));
    }
    @Test void reportExport_returnsFilteredCsv() throws Exception {
        mvc.perform(get("/api/reports/purchases").header("Authorization","Bearer "+token).param("format","csv").param("supplierId","1"))
                .andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PB-20261211-000001")));
    }
    @Test void reportEndpoints_requireAdminAuthentication() throws Exception { mvc.perform(get("/api/reports/stock")).andExpect(status().isUnauthorized()); }

    private String login() throws Exception {String body=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\""+PASSWORD+"\"}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();return JsonMapper.builder().build().readTree(body).path("data").path("accessToken").asText();}
}
