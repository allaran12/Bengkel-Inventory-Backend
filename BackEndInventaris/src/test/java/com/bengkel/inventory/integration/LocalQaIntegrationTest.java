package com.bengkel.inventory.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "QA_DB_URL", matches = "jdbc:mysql://127[.]0[.]0[.]1:[0-9]+/bengkel_test(?:[?].*)?")
class LocalQaIntegrationTest {
    @TempDir static java.nio.file.Path files;
    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;
    @Autowired com.bengkel.inventory.security.JwtTokenProvider jwt;
    private static final String PASSWORD = java.util.UUID.randomUUID().toString();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> System.getenv("QA_DB_URL"));
        registry.add("spring.datasource.username", () -> System.getenv("QA_DB_USERNAME"));
        registry.add("spring.datasource.password", () -> System.getenv("QA_DB_PASSWORD"));
        registry.add("spring.flyway.placeholders.admin-password-hash", () -> new BCryptPasswordEncoder(10).encode(PASSWORD));
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        String secret = Base64.getEncoder().encodeToString(key);
        registry.add("app.jwt.secret", () -> secret);
        registry.add("app.jwt.blacklist-file", () -> files.resolve("blacklist.txt").toString());
        registry.add("app.backup.directory", () -> files.resolve("backup").toString());
    }

    @Test
    void transactionsAndRestorePreserveInvariantsInIsolatedDatabase() throws Exception {
        assertThat(jdbc.queryForObject("SELECT DATABASE()", String.class)).isEqualTo("bengkel_test");
        assertThat(call("GET", "/products", null, null).getStatusCode().value()).isEqualTo(401);
        assertThat(call("POST", "/auth/login", Map.of("username", "admin", "password", "invalid"), null)
                .getStatusCode().value()).isEqualTo(401);
        String token = login("admin");
        jdbc.update("INSERT INTO users (username,password_hash,role_id,status) SELECT ?,?,id,'ACTIVE' FROM roles WHERE nama_role='OPERATOR'",
                "qa_operator", new BCryptPasswordEncoder(10).encode(PASSWORD));
        assertThat(call("POST", "/backups", null, login("qa_operator")).getStatusCode().value()).isEqualTo(403);

        long category = create("/categories", Map.of("namaKategori", "Oli QA"), token).path("id").asLong();
        long supplier = create("/suppliers", Map.of("namaSupplier", "Supplier QA"), token).path("id").asLong();
        JsonNode barang = create("/products", Map.of("kodeBarang", "QA-FINAL-001", "namaBarang", "Oli QA",
                "categoryId", category, "satuan", "botol", "hargaBeli", 10000, "hargaJual", 18000, "stokMinimum", 5), token);
        long id = barang.path("id").asLong();
        assertThat(barang.path("stok").asInt()).isZero();
        String date = LocalDate.now(ZoneId.of("Asia/Jakarta")) + "T10:00:00";
        create("/purchases", Map.of("supplierId", supplier, "tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", 5, "hargaBeli", 12000))), token);
        var invalid = call("POST", "/sales", Map.of("tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", 2.5, "hargaJual", 18000))), token);
        assertThat(invalid.getStatusCode().value()).isEqualTo(400);

        assertThat(parallelSales(2, id, date, 5, token)).containsExactlyInAnyOrder(201, 400);
        assertThat(stock(id)).isZero();
        create("/stock-adjustments", Map.of("productId", id, "stokFisik", 20, "alasan", "Opname QA"), token);
        assertThat(parallelSales(20, id, date, 1, token)).containsOnly(201);
        assertThat(stock(id)).isZero();

        String filename = create("/backups", null, token).path("filename").asText();
        create("/stock-adjustments", Map.of("productId", id, "stokFisik", 1, "alasan", "Setelah cadangan"), token);
        assertThat(call("POST", "/backups/restore", Map.of("filename", filename), token).getStatusCode().value()).isEqualTo(200);
        assertThat(stock(id)).isZero();

        int failures = jdbc.queryForObject("""
            SELECT COUNT(*) FROM products p
            WHERE p.stok < 0 OR p.stok <> COALESCE((SELECT SUM(m.stok_sesudah - m.stok_sebelum)
                FROM stock_movements m WHERE m.product_id=p.id), 0)
            """, Integer.class);
        assertThat(failures).isZero();
        failures = jdbc.queryForObject("""
            SELECT COUNT(*) FROM sales s WHERE s.total <> (SELECT SUM(d.subtotal) FROM sale_details d WHERE d.sale_id=s.id)
                OR s.total_keuntungan <> (SELECT SUM(d.keuntungan) FROM sale_details d WHERE d.sale_id=s.id)
            """, Integer.class);
        assertThat(failures).isZero();
        Integer sales = jdbc.queryForObject("SELECT COUNT(*) FROM sales", Integer.class);
        Integer movements = jdbc.queryForObject("SELECT COUNT(*) FROM stock_movements", Integer.class);
        assertThat(sales).isEqualTo(21);
        assertThat(movements).isEqualTo(23);
        System.out.printf("QA invariants: sales=%d movements=%d stock=%d discrepancies=0%n", sales, movements, stock(id));
        assertThat(call("POST", "/auth/logout", null, token).getStatusCode().value()).isEqualTo(200);
        assertThat(call("GET", "/products", null, token).getStatusCode().value()).isEqualTo(401);
    }

    private List<Integer> parallelSales(int count, long id, String date, int quantity, String token) throws Exception {
        var executor = Executors.newFixedThreadPool(count);
        var start = new CountDownLatch(1);
        try {
            var results = new ArrayList<java.util.concurrent.Future<Integer>>();
            for (int i = 0; i < count; i++) {
                results.add(executor.submit(() -> {
                    if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test start timeout");
                    return call("POST", "/sales", Map.of("tanggal", date, "items",
                            List.of(Map.of("productId", id, "jumlah", quantity, "hargaJual", 18000))), token)
                            .getStatusCode().value();
                }));
            }
            start.countDown();
            var statuses = new ArrayList<Integer>();
            for (var result : results) statuses.add(result.get(20, TimeUnit.SECONDS));
            return statuses;
        } finally {
            executor.shutdownNow();
        }
    }

    private int stock(long id) {
        return jdbc.queryForObject("SELECT stok FROM products WHERE id=?", Integer.class, id);
    }

    private String login(String username) {
        var response = call("POST", "/auth/login", Map.of("username", username, "password", PASSWORD), null);
        assertThat(response.getStatusCode().value()).as("login %s", username).isEqualTo(200);
        String token = response.getBody().path("data").path("accessToken").asText();
        assertThat(jwt.parse(token).getPayload().getSubject()).isEqualTo(username);
        return token;
    }

    private JsonNode create(String endpoint, Object payload, String token) {
        var response = call("POST", endpoint, payload, token);
        assertThat(response.getStatusCode().value()).as(endpoint).isEqualTo(201);
        return response.getBody().path("data");
    }

    private ResponseEntity<JsonNode> call(String verb, String path, Object body, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        if (token != null) headers.setBearerAuth(token);
        return http.exchange("/api" + path, HttpMethod.valueOf(verb), new HttpEntity<>(body, headers), JsonNode.class);
    }
}
