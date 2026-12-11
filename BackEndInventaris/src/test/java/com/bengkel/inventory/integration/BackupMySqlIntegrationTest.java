package com.bengkel.inventory.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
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

@SpringBootTest
@AutoConfigureMockMvc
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
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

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
    void backupAndRestore_preserveBothDatabaseSnapshotsAndAudit() throws Exception {
        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("username", "admin", "password", PASSWORD))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String bearer = "Bearer " + json.readTree(login).path("data").path("accessToken").asText();
        jdbc.update("INSERT INTO categories (nama_kategori, status) VALUES (?, 'ACTIVE')", "Kategori awal");

        String backup = mvc.perform(post("/api/backups").header("Authorization", bearer))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.createdAt").isString())
                .andReturn().getResponse().getContentAsString();
        var data = json.readTree(backup).path("data");
        String filename = data.path("filename").asText();
        Path original = backups.resolve(filename);
        assertThat(Files.readString(original)).contains("Kategori awal");
        assertThat(Files.size(original)).isPositive().isEqualTo(data.path("sizeBytes").asLong());
        jdbc.update("UPDATE categories SET nama_kategori = ? WHERE nama_kategori = ?", "Sebelum pemulihan", "Kategori awal");

        mvc.perform(post("/api/backups/restore").header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("filename", filename))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.filename").value(filename));

        assertThat(jdbc.queryForList("SELECT nama_kategori FROM categories", String.class)).containsExactly("Kategori awal");
        assertThat(jdbc.queryForList("SELECT aksi FROM audit_logs WHERE entitas = ? ORDER BY id", String.class, "backups"))
                .containsExactly("BACKUP", "RESTORE");
        try (var files = Files.list(backups)) {
            var safety = files.filter(path -> path.toString().endsWith(".sql") && !path.equals(original)).toList();
            assertThat(safety).hasSize(1);
            assertThat(Files.readString(safety.get(0))).contains("Sebelum pemulihan");
        }
    }
}
