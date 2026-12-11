package com.bengkel.inventory.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bengkel.inventory.BengkelInventoryApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = BengkelInventoryApplication.class)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureMockMvc
@Import(FlywaySchemaIntegrationTest.TestEndpointConfig.class)
class FlywaySchemaIntegrationTest {

    private static final String TEMPORARY_PASSWORD = "GantiPasswordSementara!2026";
    private static final String ADMIN_PASSWORD_HASH = new BCryptPasswordEncoder().encode(TEMPORARY_PASSWORD);
    private static final String JWT_SECRET = java.util.Base64.getEncoder()
            .encodeToString("integration-test-jwt-secret-with-more-than-32-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0.36")
            .withDatabaseName("bengkel_inventory")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.flyway.placeholders.admin-password-hash", () -> ADMIN_PASSWORD_HASH);
        registry.add("app.jwt.secret", () -> JWT_SECRET);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void cleanCategoryTestData() {
        jdbcTemplate.update("DELETE FROM audit_logs WHERE entitas = 'categories'");
        jdbcTemplate.update("DELETE FROM categories");
        jdbcTemplate.update("DELETE FROM audit_logs WHERE entitas = 'suppliers'");
        jdbcTemplate.update("DELETE FROM suppliers");
    }

    @Test
    void applicationStartsWithValidatedSchemaAndFlywaySeed() {
        Integer migrationCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM flyway_schema_history WHERE success = TRUE", Integer.class);
        Integer schemaTableCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' AND table_name <> 'flyway_schema_history'", Integer.class);
        Integer roleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles", Integer.class);
        Integer adminCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username = 'admin'", Integer.class);
        String adminHash = jdbcTemplate.queryForObject("SELECT password_hash FROM users WHERE username = 'admin'", String.class);

        assertEquals(2, migrationCount);
        assertEquals(13, schemaTableCount);
        assertEquals(2, roleCount);
        assertEquals(1, adminCount);
        assertTrue(adminHash.startsWith("$2a$"));
        assertTrue(new BCryptPasswordEncoder().matches(TEMPORARY_PASSWORD, adminHash));
    }

    @Test
    void loginWithValidCredentials_returnsJwtAndAuditsSuccess() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.expiresIn").value(28800))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.namaRole").value("ADMIN"));
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE aksi = 'LOGIN_SUCCESS'", Integer.class) >= 1);
    }

    @Test
    void categoriesCanBeCreatedListedAndDeactivated() throws Exception {
        String token = loginAndGetToken();
        String created = mockMvc.perform(post("/api/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"namaKategori\":\"Oli\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.namaKategori").value("Oli"))
                .andReturn().getResponse().getContentAsString();
        Long categoryId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(created).path("data").path("id").asLong();

        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + token)
                        .param("nama", "ol").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].namaKategori").value("Oli"))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + token)
                        .param("status", "ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(put("/api/categories/{id}", categoryId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaKategori\":\"Oli\",\"status\":\"INACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE entitas = 'categories'", Integer.class) >= 2);
    }

    @Test
    void categoriesRejectCaseInsensitiveDuplicateWithConflict() throws Exception {
        String token = loginAndGetToken();
        mockMvc.perform(post("/api/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"namaKategori\":\"Oli\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/categories").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"namaKategori\":\"oli\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_DATA"));
    }

    @Test
    void categoriesRejectInvalidStatusFilterAsBadRequest() throws Exception {
        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + loginAndGetToken())
                        .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void suppliersCanBeCreatedSearchedListedAndDeactivated() throws Exception {
        String token = loginAndGetToken();
        String created = mockMvc.perform(post("/api/suppliers").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaSupplier\":\"CV Sumber Oli\",\"alamat\":\"Jl. Raya 1\",\"telepon\":\"0812345678\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.namaSupplier").value("CV Sumber Oli"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();
        Long supplierId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(created).path("data").path("id").asLong();

        mockMvc.perform(get("/api/suppliers").header("Authorization", "Bearer " + token)
                        .param("keyword", "081234").param("page", "0").param("size", "10")
                        .param("sort", "telepon,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].namaSupplier").value("CV Sumber Oli"))
                .andExpect(jsonPath("$.data.sort").value("telepon,desc"));

        mockMvc.perform(put("/api/suppliers/{id}", supplierId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"namaSupplier\":\"CV Sumber Oli\",\"alamat\":\"Jl. Raya 1\",\"telepon\":\"0812345678\",\"status\":\"INACTIVE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        mockMvc.perform(get("/api/suppliers").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0));
        mockMvc.perform(get("/api/suppliers").header("Authorization", "Bearer " + token).param("status", "ALL"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1));
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE entitas = 'suppliers' AND aksi = 'CREATE'", Integer.class) >= 1);
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE entitas = 'suppliers' AND aksi = 'STATUS_CHANGE'", Integer.class) >= 1);
    }

    @Test
    void supplierNameIsRequiredAndSortMustBeWhitelisted() throws Exception {
        String token = loginAndGetToken();
        mockMvc.perform(post("/api/suppliers").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"namaSupplier\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mockMvc.perform(get("/api/suppliers").header("Authorization", "Bearer " + token)
                        .param("sort", "username,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    private String loginAndGetToken() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(response)
                .path("data").path("accessToken").asText();
    }

    @Test
    void loginWithWrongPassword_returnsGenericUnauthorizedAndAuditsFailure() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Username atau password salah"));
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE aksi = 'LOGIN_FAILED'", Integer.class) >= 1);
    }

    @Test
    void loginWithBlankFields_returnsValidationResponse() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\" \",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    void protectedRequestWithoutToken_returnsJsonUnauthorized() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void logoutBlacklistsTokenAndReturnsJsonForbiddenForDeniedRole() throws Exception {
        String token = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString();
        String accessToken = new com.fasterxml.jackson.databind.ObjectMapper().readTree(token)
                .path("data").path("accessToken").asText();

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout berhasil"));
        mockMvc.perform(get("/api/dashboard/summary").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
        assertTrue(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs WHERE aksi = 'LOGOUT'", Integer.class) >= 1);

        mockMvc.perform(get("/test/forbidden").header("Authorization", "Bearer " +
                        getNewToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.status").value(403));
    }

    private String getNewToken() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"" + TEMPORARY_PASSWORD + "\"}"))
                .andReturn().getResponse().getContentAsString();
        return new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).path("data").path("accessToken").asText();
    }

    @TestConfiguration
    static class TestEndpointConfig {

        @Bean
        TestAuthorizationController testAuthorizationController() {
            return new TestAuthorizationController();
        }
    }

    @RestController
    static class TestAuthorizationController {

        @GetMapping("/test/forbidden")
        @PreAuthorize("denyAll()")
        String forbidden() {
            return "unreachable";
        }
    }
}
