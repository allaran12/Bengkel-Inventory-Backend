package com.bengkel.inventory.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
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
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@EnabledIfEnvironmentVariable(named = "MYSQLDUMP_PATH", matches = ".+")
@EnabledIfEnvironmentVariable(named = "MYSQL_PATH", matches = ".+")
class BackupMySqlIntegrationTest {
    private static final String PASSWORD = "inventory-test-only";
    private static final String JDBC_PASSWORD = "inventory # test; \"quoted\"";

    // Use the MySQL 8.0 native plugin so installations with a MariaDB CLI can run this test too.
    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.36")
            .withDatabaseName("bengkel_inventory").withUsername("test").withPassword(JDBC_PASSWORD)
            .withCommand("--default-authentication-plugin=mysql_native_password");

    @TempDir static Path backups;
    @Autowired JdbcTemplate jdbc;
    @Autowired TestRestTemplate http;
    @Autowired ObjectMapper json;
    private String token;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        String hash = new BCryptPasswordEncoder().encode(PASSWORD);
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.flyway.placeholders.admin-password-hash", () -> hash);
        registry.add("app.jwt.secret", () -> Base64.getEncoder().encodeToString(secret));
        registry.add("app.jwt.blacklist-file", () -> backups.resolve("test-blacklist.txt").toString());
        registry.add("app.backup.directory", backups::toString);
    }

    @Test
    void inventoryFlow_preservesDataAcrossBackupAndRejectsSalesDuringRestore() throws Exception {
        jdbc.update("UPDATE users SET role_id=(SELECT id FROM roles WHERE nama_role='OWNER') WHERE username='admin'");
        var login = Map.of("username", "admin", "password", PASSWORD);
        assertThat(body(post("/api/auth/login", Map.of("username", "admin", "password", "wrong"), 401))
                .path("code").asText()).isEqualTo("INVALID_CREDENTIALS");
        token = body(post("/api/auth/login", login, 200)).path("data").path("accessToken").asText();
        assertThat(token).isNotBlank();
        long category = create("/api/categories", Map.of("namaKategori", "Oli Uji")).path("id").asLong();
        post("/api/categories", Map.of("namaKategori", "OLI UJI"), 409);
        long supplier = create("/api/suppliers", Map.of("namaSupplier", "Supplier Oli Uji")).path("id").asLong();
        var product = create("/api/products", Map.of("kodeBarang", "UJI-OLI-001", "namaBarang", "Oli Mesin Uji",
                "categoryId", category, "satuan", "botol", "hargaBeli", 12000, "hargaJual", 18000, "stokMinimum", 5));
        long id = product.path("id").asLong();
        assertThat(product.path("stok").asInt(-1)).isZero();
        assertThat(product.path("namaSupplierTerakhir").isNull()).isTrue();

        LocalDate day = LocalDate.now(ZoneId.of("Asia/Jakarta"));
        String dateTime = day + "T10:00:00";
        String period = "?startDate=" + day + "&endDate=" + day;
        var purchase = create("/api/purchases", Map.of("supplierId", supplier, "tanggal", dateTime,
                "items", List.of(Map.of("productId", id, "jumlah", 10, "hargaBeli", 12000))));
        assertThat(purchase.path("nomorTransaksi").asText()).startsWith("PB-");
        assertThat(purchase.path("total").decimalValue()).isEqualByComparingTo("120000");
        assertThat(get("/api/purchases/" + purchase.path("id").asLong()).path("details")).hasSize(1);
        assertThat(get("/api/products/" + id).path("namaSupplierTerakhir").asText()).isEqualTo("Supplier Oli Uji");
        assertStock(id, 10);

        var sale = create("/api/sales", sale(id, dateTime, 4));
        String saleNumber = sale.path("nomorTransaksi").asText();
        assertThat(saleNumber).startsWith("PJ-");
        assertThat(sale.path("total").decimalValue()).isEqualByComparingTo("72000");
        assertThat(sale.path("totalModal").decimalValue()).isEqualByComparingTo("48000");
        assertThat(sale.path("totalKeuntungan").decimalValue()).isEqualByComparingTo("24000");
        assertThat(get("/api/sales/" + sale.path("id").asLong()).path("details")).hasSize(1);
        assertThat(body(post("/api/sales", sale(id, dateTime, 7), 400)).path("code").asText())
                .isEqualTo("INSUFFICIENT_STOCK");
        assertStock(id, 6);
        assertThat(get("/api/sales").path("totalElements").asInt()).isEqualTo(1);
        assertThat(get("/api/stock-movements?productId=" + id).path("totalElements").asInt()).isEqualTo(2);

        var adjustment = create("/api/stock-adjustments", Map.of("productId", id, "stokFisik", 4, "alasan", "Stok opname uji"));
        assertThat(adjustment.path("selisih").asInt()).isEqualTo(-2);
        assertStock(id, 4);
        var movements = get("/api/stock-movements?productId=" + id).path("content");
        assertThat(movements).hasSize(3);
        assertThat(movements).extracting(row -> row.path("tipe").asText())
                .containsExactlyInAnyOrder("PURCHASE_IN", "SALE_OUT", "ADJUSTMENT_OUT");

        var dashboard = get("/api/dashboard/summary" + period);
        assertThat(dashboard.path("jumlahStokRendah").asInt()).isEqualTo(1);
        assertThat(dashboard.path("barangPerluDibeli").path(0).path("satuan").asText()).isEqualTo("botol");
        assertThat(dashboard.path("nilaiPembelian").decimalValue()).isEqualByComparingTo("120000");
        assertThat(dashboard.path("nilaiPenjualan").decimalValue()).isEqualByComparingTo("72000");
        assertThat(dashboard.path("keuntungan").decimalValue()).isEqualByComparingTo("24000");
        assertThat(dashboard.path("transaksiTerbaru")).hasSize(2);
        assertThat(get("/api/reports/profit" + period).path("content").get(0).path("totalKeuntungan").decimalValue())
                .isEqualByComparingTo("24000");
        assertThat(get("/api/reports/purchases" + period).path("totalElements").asInt()).isEqualTo(1);
        assertThat(get("/api/reports/sales" + period).path("totalElements").asInt()).isEqualTo(1);
        assertThat(get("/api/reports/stock?stockStatus=LOW").path("totalElements").asInt()).isEqualTo(1);
        assertThat(get("/api/price-histories?productId=" + id).path("content")).isEmpty();
        assertThat(get("/api/reports/sales?startDate=" + day.plusDays(1)).path("totalElements").asInt()).isZero();
        var csv = request(HttpMethod.GET, "/api/reports/profit" + period + "&format=csv", null);
        assertThat(csv.getStatusCode().value()).isEqualTo(200);
        assertThat(csv.getHeaders().getContentType().toString()).startsWith("text/csv");
        assertThat(csv.getBody()).contains(saleNumber, "24000.00");
        assertThat(request(HttpMethod.GET, "/api/stock-movements?productId=" + id + "&format=csv", null).getBody())
                .contains("PURCHASE_IN", "SALE_OUT", "ADJUSTMENT_OUT");

        var backup = create("/api/backups", null);
        String filename = backup.path("filename").asText();
        Path original = backups.resolve(filename);
        assertThat(Files.readString(original)).contains("UJI-OLI-001", saleNumber);
        assertThat(Files.size(original)).isPositive().isEqualTo(backup.path("sizeBytes").asLong());
        assertThat(backup.path("createdAt").isTextual()).isTrue();
        create("/api/stock-adjustments", Map.of("productId", id, "stokFisik", 3, "alasan", "Sebelum pemulihan"));
        assertStock(id, 3);

        CompletableFuture<ResponseEntity<String>> restoring;
        // Hold a metadata lock so mysql cannot finish importing before the concurrent request reaches the gate.
        try (var connection = jdbc.getDataSource().getConnection()) {
            connection.setAutoCommit(false);
            try (var statement = connection.prepareStatement("SELECT id FROM products WHERE id = ? FOR UPDATE")) {
                statement.setLong(1, id);
                try (var rows = statement.executeQuery()) {
                    assertThat(rows.next()).isTrue();
                }
                restoring = CompletableFuture.supplyAsync(() ->
                        request(HttpMethod.POST, "/api/backups/restore", Map.of("filename", filename)));
                await().atMost(Duration.ofSeconds(25)).until(() -> safetyBackups(original).size() == 1);
                var rejected = post("/api/sales", sale(id, dateTime, 1), 409);
                assertThat(body(rejected).path("code").asText()).isEqualTo("CONCURRENT_UPDATE");
            } finally {
                connection.rollback();
            }
        }
        var restored = restoring.get(30, TimeUnit.SECONDS);
        assertThat(restored.getStatusCode().value()).isEqualTo(200);
        assertThat(body(restored).path("data").path("filename").asText()).isEqualTo(filename);
        assertStock(id, 4);
        assertThat(get("/api/sales").path("totalElements").asInt()).isEqualTo(1);
        assertThat(get("/api/stock-adjustments").path("totalElements").asInt()).isEqualTo(1);
        create("/api/categories", Map.of("namaKategori", "Transaksi tulis setelah pemulihan"));

        assertThat(jdbc.queryForList("SELECT aksi FROM audit_logs WHERE entitas = ? ORDER BY id", String.class, "backups"))
                .containsExactly("BACKUP", "RESTORE");
        var safety = safetyBackups(original);
        assertThat(safety).hasSize(1);
        assertThat(Files.readString(safety.get(0))).contains("Sebelum pemulihan");
        post("/api/auth/logout", null, 200);
        assertThat(request(HttpMethod.GET, "/api/products/" + id, null).getStatusCode().value()).isEqualTo(401);
    }

    private static Map<String, Object> sale(long id, String dateTime, int quantity) {
        return Map.of("tanggal", dateTime, "items", List.of(Map.of("productId", id, "jumlah", quantity, "hargaJual", 18000)));
    }

    private void assertStock(long id, int expected) throws Exception {
        assertThat(get("/api/products/" + id).path("stok").asInt(-1)).isEqualTo(expected);
    }

    private List<Path> safetyBackups(Path original) throws Exception {
        try (var files = Files.list(backups)) {
            return files.filter(path -> path.toString().endsWith(".sql") && !path.equals(original)).toList();
        }
    }

    private JsonNode get(String path) throws Exception {
        var response = request(HttpMethod.GET, path, null);
        assertThat(response.getStatusCode().value()).as("GET %s", path).isEqualTo(200);
        return body(response).path("data");
    }

    private JsonNode create(String path, Object payload) throws Exception {
        return body(post(path, payload, 201)).path("data");
    }

    private ResponseEntity<String> post(String path, Object payload, int expectedStatus) {
        var response = request(HttpMethod.POST, path, payload);
        assertThat(response.getStatusCode().value()).as("POST %s", path).isEqualTo(expectedStatus);
        return response;
    }

    private ResponseEntity<String> request(HttpMethod method, String path, Object payload) {
        var headers = new HttpHeaders();
        if (token != null) headers.setBearerAuth(token);
        return http.exchange(path, method, new HttpEntity<>(payload, headers), String.class);
    }

    private JsonNode body(ResponseEntity<String> response) throws Exception {
        return json.readTree(response.getBody());
    }
}
