package com.bengkel.inventory.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
    @TempDir static Path files;
    @Autowired TestRestTemplate http;
    @Autowired JdbcTemplate jdbc;
    @Autowired @Qualifier("requestMappingHandlerMapping")
    org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping mappings;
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
        int endpoints = 0;
        for (var mapping : mappings.getHandlerMethods().entrySet()) {
            if (!mapping.getValue().getBeanType().getPackageName().startsWith("com.bengkel.inventory")) continue;
            for (String path : mapping.getKey().getPatternValues()) {
                for (var method : mapping.getKey().getMethodsCondition().getMethods()) {
                    if (path.equals("/api/auth/login")) continue;
                    String concrete = path.substring(4).replace("{id}", "1");
                    assertThat(call(method.name(), concrete, null, null).getStatusCode().value())
                            .as("%s %s", method, path).isEqualTo(401);
                    endpoints++;
                }
            }
        }
        assertThat(endpoints).isEqualTo(30);
        assertThat(call("POST", "/auth/login", Map.of("username", "admin", "password", "invalid"), null)
                .getStatusCode().value()).isEqualTo(401);
        String token = login("admin");
        jdbc.update("INSERT INTO users (username,password_hash,role_id,status) SELECT ?,?,id,'ACTIVE' FROM roles WHERE nama_role='OPERATOR'",
                "qa_operator", new BCryptPasswordEncoder(10).encode(PASSWORD));
        String operator = login("qa_operator");
        assertThat(call("POST", "/backups", null, operator).getStatusCode().value()).isEqualTo(403);
        assertThat(call("POST", "/backups/restore", Map.of("filename", "bengkel_inventory_20000101_000000.sql"),
                operator).getStatusCode().value()).isEqualTo(403);

        long category = create("/categories", Map.of("namaKategori", "Oli QA"), token).path("id").asLong();
        long supplier = create("/suppliers", Map.of("namaSupplier", "Supplier QA"), token).path("id").asLong();
        jdbc.update("INSERT INTO users (username,password_hash,role_id,status) SELECT ?,?,id,'ACTIVE' FROM roles WHERE nama_role='OWNER'",
                "qa_owner", new BCryptPasswordEncoder(10).encode(PASSWORD));
        String owner = login("qa_owner");
        assertThat(call("POST", "/backups/restore", Map.of("filename", "bengkel_inventory_20000101_000000.sql"),
                token).getStatusCode().value()).isEqualTo(403);
        assertThat(call("POST", "/suppliers", Map.of("namaSupplier", "  supplier   QA "), token)
                .getStatusCode().value()).isEqualTo(409);
        assertThat(call("GET", "/dashboard/summary?startDate=oops", null, token).getStatusCode().value()).isEqualTo(400);
        assertThat(call("GET", "/products/bad", null, token).getStatusCode().value()).isEqualTo(400);
        String date = LocalDate.now(ZoneId.of("Asia/Jakarta")) + "T10:00:00";
        var product = Map.of("kodeBarang", "QA-FINAL-001", "namaBarang", "Oli QA",
                "categoryId", category, "satuan", "botol", "hargaBeli", 12000, "hargaJual", 18000,
                "stokMinimum", 5);
        var initial = Map.of("supplierId", supplier, "tanggal", date,
                "referensi", "00000000000000000000000000000001", "items",
                List.of(Map.of("barangBaru", product, "jumlah", 5, "hargaBeli", 12000)));
        long id = create("/purchases", initial, owner).path("details").get(0).path("productId").asLong();
        assertThat(call("POST", "/purchases", initial, owner).getStatusCode().value()).isEqualTo(409);
        assertThat(call("POST", "/purchases", Map.of("supplierId", supplier, "tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", 1, "hargaBeli", 1))), token).getStatusCode().value()).isEqualTo(400);
        assertThat(call("POST", "/stock-adjustments", Map.of("productId", id, "stokFisik", 6, "alasan", "Uji"), token)
                .getStatusCode().value()).isEqualTo(400);
        for (String actor : List.of(token, operator, owner)) {
            assertThat(call("POST", "/sales", Map.of("tanggal", date, "items",
                    List.of(Map.of("productId", id, "jumlah", 1, "hargaJual", 16000))), actor)
                    .getStatusCode().value()).isEqualTo(400);
        }
        assertThat(stock(id)).isEqualTo(5);
        var invalid = call("POST", "/sales", Map.of("tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", 2.5, "hargaJual", 18000))), token);
        assertThat(invalid.getStatusCode().value()).isEqualTo(400);

        assertThat(parallelSales(2, id, date, 5, token)).containsExactlyInAnyOrder(201, 400);
        assertThat(stock(id)).isZero();
        restock(id, supplier, date, 20, token);
        assertThat(parallelSales(20, id, date, 1, token)).containsOnly(201);
        assertThat(stock(id)).isZero();

        String filename = create("/backups", null, token).path("filename").asText();
        restock(id, supplier, date, 1, token);
        assertThat(call("POST", "/backups/restore", Map.of("filename", filename), owner).getStatusCode().value()).isEqualTo(200);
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
        assertThat(jdbc.queryForObject("""
            SELECT COUNT(*) FROM purchases p
            WHERE p.total <> (SELECT SUM(d.subtotal) FROM purchase_details d WHERE d.purchase_id=p.id)
            """, Integer.class)).isZero();
        assertThat(jdbc.queryForObject("""
            SELECT COUNT(*) FROM stock_movements m WHERE CASE m.tipe
                WHEN 'PURCHASE_IN' THEN NOT EXISTS (SELECT 1 FROM purchases p WHERE p.id=m.sumber_id)
                WHEN 'SALE_OUT' THEN NOT EXISTS (SELECT 1 FROM sales s WHERE s.id=m.sumber_id)
                ELSE NOT EXISTS (SELECT 1 FROM stock_adjustments a WHERE a.id=m.sumber_id) END
            """, Integer.class)).isZero();
        Integer sales = jdbc.queryForObject("SELECT COUNT(*) FROM sales", Integer.class);
        Integer movements = jdbc.queryForObject("SELECT COUNT(*) FROM stock_movements", Integer.class);
        assertThat(sales).isEqualTo(21);
        assertThat(movements).isEqualTo(23);
        System.out.printf("QA invariants: sales=%d movements=%d stock=%d discrepancies=0%n", sales, movements, stock(id));
        verifyFailedRestoreRecoversOriginalState(filename, owner);
        if ("true".equals(System.getenv("QA_LOAD"))) verifyLargeDataset(category, token);
        restock(id, supplier, date, 16, token);
        var discount = Map.of("hargaJual", 18000, "diskonAktif", true, "hargaDiskon", 16000);
        String prices = "/products/" + id + "/prices";
        assertThat(call("PUT", prices, discount, token).getStatusCode().value()).isEqualTo(403);
        assertThat(call("PUT", prices, discount, owner).getStatusCode().value()).isEqualTo(200);
        var order = Map.of("tanggal", "2001-01-01T01:00:00", "items",
                List.of(Map.of("productId", id, "jumlah", 6, "hargaJual", 16000)),
                "referensi", "00000000000000000000000000000002");
        var bulk = create("/sales", order, operator);
        assertThat(call("POST", "/sales", order, operator).getStatusCode().value()).isEqualTo(409);
        assertThat(bulk.get("username").asText()).isEqualTo("qa_operator");
        assertThat(stock(id)).isEqualTo(10);
        assertThat(bulk.path("total").asLong()).isEqualTo(96000);
        assertThat(bulk.path("totalKeuntungan").asLong()).isEqualTo(24000);
        assertThat(bulk.path("tanggal").asText()).doesNotStartWith("2001");
        var summary = call("GET", "/dashboard/summary", null, owner).getBody().path("data");
        assertThat(summary.get("selisihStok").asInt()).isZero();
        assertThat(summary.get("selisihTransaksi").asInt()).isZero();
        assertThat(summary.get("nilaiPenjualan").asLong()).isEqualTo(546000);
        jdbc.update("UPDATE sales SET total=total+1 WHERE id=?", bulk.get("id").asLong());
        jdbc.update("UPDATE products SET stok=stok+1 WHERE id=?", id);
        var flagged = call("GET", "/dashboard/summary", null, owner).getBody().path("data");
        assertThat(flagged.get("selisihTransaksi").asInt()).isEqualTo(1);
        assertThat(flagged.get("selisihStok").asInt()).isEqualTo(1);
        jdbc.update("UPDATE sales SET total=total-1 WHERE id=?", bulk.get("id").asLong());
        jdbc.update("UPDATE products SET stok=stok-1 WHERE id=?", id);
        assertThat(call("PUT", prices, Map.of("hargaJual", 18000, "diskonAktif", false), owner)
                .getStatusCode().value()).isEqualTo(200);
        assertThat(call("POST", "/sales", Map.of("tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", 1, "hargaJual", 16000))), token)
                .getStatusCode().value()).isEqualTo(400);
        assertThat(call("GET", "/sales/" + bulk.get("id").asLong(), null, token).getBody()
                .path("data").path("total").asLong()).isEqualTo(96000);
        verifyConcurrentSaleAndAdjustment(id, date, token);
        verifyWholesaleRounding(category, supplier, date, token, owner);
        assertThat(call("POST", "/auth/logout", null, token).getStatusCode().value()).isEqualTo(200);
        assertThat(call("GET", "/products", null, token).getStatusCode().value()).isEqualTo(401);
    }

    private void verifyWholesaleRounding(long category, long supplier, String date, String admin, String owner) {
        var draft = Map.of("kodeBarang", "QA-FINAL-002", "namaBarang", "Oli QA", "categoryId", category,
                "satuan", "botol", "hargaBeli", new java.math.BigDecimal("8.33"), "hargaJual", 15, "stokMinimum", 1);
        var purchase = create("/purchases", Map.of("supplierId", supplier, "tanggal", date,
                "items", List.of(Map.of("barangBaru", draft, "jumlah", 12, "hargaGrosir", 100))), admin);
        assertThat(purchase.get("total").decimalValue()).isEqualByComparingTo("100");
        long product = purchase.get("details").get(0).get("productId").asLong();
        var first = Map.of("tanggal", date, "items", List.of(Map.of("productId", product, "jumlah", 5, "hargaJual", 15)));
        assertThat(call("POST", "/sales", first, admin).getStatusCode().value()).isEqualTo(400);
        assertThat(call("PUT", "/products/" + product + "/prices", Map.of("hargaJual", 15, "diskonAktif", false),
                owner).getStatusCode().value()).isEqualTo(200);
        var sale = create("/sales", first, admin);
        var last = create("/sales", Map.of("tanggal", date, "items",
                List.of(Map.of("productId", product, "jumlah", 7, "hargaJual", 15))), admin);
        assertThat(sale.get("totalModal").decimalValue()).isEqualByComparingTo("41.67");
        assertThat(last.get("totalModal").decimalValue()).isEqualByComparingTo("58.33");
        assertThat(stock(product)).isZero();
        assertThat(call("GET", "/dashboard/summary", null, owner).getBody().path("data").get("selisihTransaksi").asInt()).isZero();
    }

    private void restock(long id, long supplier, String date, int quantity, String token) {
        create("/purchases", Map.of("supplierId", supplier, "tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", quantity, "hargaBeli", 12000))), token);
    }

    private void verifyConcurrentSaleAndAdjustment(long id, String date, String token) throws Exception {
        assertThat(parallelRequests(List.of(
                () -> sell(id, date, 3, token),
                () -> call("POST", "/stock-adjustments", Map.of("productId", id, "stokFisik", 6,
                        "alasan", "Penyesuaian paralel"), token).getStatusCode().value())))
                .containsExactly(201, 201);
        int finalStock = stock(id);
        assertThat(finalStock).isIn(3, 6);
        assertThat(jdbc.queryForObject("""
            SELECT SUM(stok_sesudah - stok_sebelum) FROM stock_movements WHERE product_id=?
            """, Integer.class, id)).isEqualTo(finalStock);
        System.out.printf("QA parallel sale and adjustment: stock=%d, movement balance=%d%n", finalStock, finalStock);
    }

    private void verifyFailedRestoreRecoversOriginalState(String filename, String token) throws Exception {
        String categoryName = "Kategori sebelum pemulihan gagal";
        create("/categories", Map.of("namaKategori", categoryName), token);
        String damagedFilename = "bengkel_inventory_20000101_000000.sql";
        Path backups = files.resolve("backup");
        String dump = Files.readString(backups.resolve(filename));
        int footer = dump.lastIndexOf("-- Dump completed on ");
        assertThat(footer).isPositive();
        String pause = "SELECT SLEEP(20)";
        Files.writeString(backups.resolve(damagedFilename),
                dump.substring(0, footer) + pause + ";\n" + dump.substring(footer));

        var restoring = CompletableFuture.supplyAsync(() ->
                call("POST", "/backups/restore", Map.of("filename", damagedFilename), token));
        long session = await().atMost(Duration.ofSeconds(10)).until(() -> jdbc.queryForList("""
                SELECT ID FROM information_schema.PROCESSLIST
                WHERE DB = DATABASE() AND USER = SUBSTRING_INDEX(CURRENT_USER(), '@', 1) AND INFO = ?
                """, Long.class, pause).stream().findFirst().orElse(null), id -> id != null);
        try {
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM categories WHERE nama_kategori=?",
                    Integer.class, categoryName)).isZero();
            assertThat(call("GET", "/products", null, token).getStatusCode().value()).isEqualTo(409);
        } finally {
            jdbc.execute("KILL CONNECTION " + session);
        }
        var response = restoring.get(15, TimeUnit.SECONDS);
        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM categories WHERE nama_kategori=?",
                Integer.class, categoryName)).isEqualTo(1);
        assertThat(response.getBody().path("message").asText()).contains("keadaan sebelum pemulihan");
        assertThat(call("GET", "/products", null, token).getStatusCode().value()).isEqualTo(200);
    }

    private void verifyLargeDataset(long category, String token) {
        long admin = jdbc.queryForObject("SELECT id FROM users WHERE username='admin'", Long.class);
        String digits = "WITH d(n) AS (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 "
                + "UNION ALL SELECT 4 UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 "
                + "UNION ALL SELECT 8 UNION ALL SELECT 9) ";
        jdbc.update("INSERT INTO products (kode_barang,nama_barang,category_id,satuan) " + digits + """
            SELECT CONCAT('LOAD-', a.n,b.n,c.n,e.n), CONCAT('Barang QA ',a.n,b.n,c.n,e.n), ?, 'pcs'
            FROM d a CROSS JOIN d b CROSS JOIN d c CROSS JOIN d e
            """, category);
        jdbc.update("INSERT INTO stock_adjustments (product_id,stok_sistem,stok_fisik,selisih,alasan,tanggal,created_by) "
                + digits + """
            SELECT p.id, MOD(d.n,2), 1-MOD(d.n,2), 1-2*MOD(d.n,2), 'Data kapasitas QA',
                   DATE_ADD(CURRENT_DATE, INTERVAL d.n SECOND), ?
            FROM products p CROSS JOIN d WHERE p.kode_barang LIKE 'LOAD-%'
            """, admin);
        jdbc.update("""
            INSERT INTO stock_movements (product_id,tipe,sumber_id,jumlah,stok_sebelum,stok_sesudah,tanggal,created_by)
            SELECT product_id, IF(selisih > 0, 'ADJUSTMENT_IN', 'ADJUSTMENT_OUT'), id,
                   ABS(selisih), stok_sistem, stok_fisik, tanggal, created_by
            FROM stock_adjustments WHERE alasan='Data kapasitas QA'
            """);
        for (String route : List.of("/products?size=20", "/dashboard/summary", "/reports/stock?size=20",
                "/stock-movements?size=20", "/stock-movements?format=csv")) {
            long start = System.nanoTime();
            if (route.endsWith("format=csv")) {
                var headers = new HttpHeaders();
                headers.setBearerAuth(token);
                var response = http.exchange("/api" + route, HttpMethod.GET, new HttpEntity<>(headers), String.class);
                assertThat(response.getStatusCode().value()).isEqualTo(200);
                assertThat(response.getBody().lines().count()).isEqualTo(100024);
            } else {
                assertThat(call("GET", route, null, token).getStatusCode().value()).isEqualTo(200);
            }
            System.out.printf("QA capacity %s elapsed=%dms%n", route,
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
        }
    }

    private List<Integer> parallelSales(int count, long id, String date, int quantity, String token) throws Exception {
        var sales = java.util.Collections.<Callable<Integer>>nCopies(count, () -> sell(id, date, quantity, token));
        return parallelRequests(sales);
    }

    private int sell(long id, String date, int quantity, String token) {
        return call("POST", "/sales", Map.of("tanggal", date, "items",
                List.of(Map.of("productId", id, "jumlah", quantity, "hargaJual", 18000))), token)
                .getStatusCode().value();
    }

    private List<Integer> parallelRequests(List<Callable<Integer>> requests) throws Exception {
        var executor = Executors.newFixedThreadPool(requests.size());
        var start = new CountDownLatch(1);
        try {
            var results = new ArrayList<java.util.concurrent.Future<Integer>>();
            for (var request : requests) {
                results.add(executor.submit(() -> {
                    if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test start timeout");
                    return request.call();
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
