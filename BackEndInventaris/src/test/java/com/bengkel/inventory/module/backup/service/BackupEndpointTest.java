package com.bengkel.inventory.module.backup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.config.AppProperties;
import com.bengkel.inventory.config.SecurityConfig;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.backup.controller.BackupController;
import com.bengkel.inventory.module.sale.controller.SaleController;
import com.bengkel.inventory.module.sale.service.SaleService;
import com.bengkel.inventory.security.JwtTokenProvider;
import com.bengkel.inventory.security.TokenBlacklist;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@WebMvcTest({BackupController.class, SaleController.class})
@Import({SecurityConfig.class, BackupServiceImpl.class})
@EnableConfigurationProperties(AppProperties.class)
@ActiveProfiles("test")
class BackupEndpointTest {
    private static final String DUMP = "-- MySQL dump\nSELECT 1;\n-- Dump completed on 2026-12-12\n";
    private static final String CURRENT_DUMP = DUMP + "\n" + BackupServiceImpl.SCHEMA_MARKER + "\n";
    private static final String FILENAME = "bengkel_inventory_20261212_080000.sql";

    @TempDir static Path directory;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean MysqlBackupProcess mysql;
    @MockitoBean AuditLogService audit;
    @MockitoBean SaleService sales;
    @MockitoBean JwtTokenProvider jwt;
    @MockitoBean TokenBlacklist blacklist;
    @MockitoBean UserDetailsService users;

    @DynamicPropertySource
    static void backupDirectory(DynamicPropertyRegistry registry) {
        registry.add("app.backup.directory", directory::toString);
    }

    @Test
    void endpoints_rejectOperator() throws Exception {
        authenticate("OPERATOR");
        mvc.perform(post("/api/backups").header("Authorization", "Bearer test"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        mvc.perform(restore(""))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("FORBIDDEN"));
        verifyNoInteractions(mysql, audit);
    }

    @Test
    void restore_rejectsTraversalAndMissingFile() throws Exception {
        authenticate("OWNER");
        mvc.perform(restore("../" + FILENAME))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        mvc.perform(restore("bengkel_inventory_20000101_000000.sql"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
        verifyNoInteractions(mysql, audit);
    }

    @Test
    void backup_publishesNonEmptyFileAndAudits() throws Exception {
        authenticate("ADMIN");
        stubDump();
        String response = mvc.perform(post("/api/backups").header("Authorization", "Bearer test"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.sizeBytes").value(CURRENT_DUMP.length()))
                .andExpect(jsonPath("$.data.createdAt").isString()).andReturn().getResponse().getContentAsString();
        String filename = json.readTree(response).path("data").path("filename").asText();
        assertThat(filename).matches("bengkel_inventory_[0-9]{8}_[0-9]{6}\\.sql");
        assertThat(directory.resolve(filename)).hasContent(CURRENT_DUMP);
        verify(audit).record(eq(AuditAction.BACKUP), eq("backups"), isNull(), any());
    }

    @Test
    void restore_rejectsOldSchemaBeforeImport() throws Exception {
        authenticate("OWNER");
        Files.writeString(directory.resolve(FILENAME), DUMP);
        mvc.perform(restore(FILENAME)).andExpect(status().isBadRequest());
        verifyNoInteractions(mysql);
    }

    @Test
    void restore_rejectsOrdinaryTextBeforeTouchingTheDatabase() throws Exception {
        authenticate("OWNER");
        Files.writeString(directory.resolve(FILENAME), "Catatan inventaris");
        mvc.perform(restore(FILENAME)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        org.mockito.Mockito.verifyNoInteractions(mysql);
    }

    @Test
    void restore_createsSafetyBackupBeforeImportAndAudits() throws Exception {
        authenticate("OWNER");
        Path file = Files.writeString(directory.resolve(FILENAME), CURRENT_DUMP);
        stubDump();
        var steps = inOrder(mysql, audit);
        mvc.perform(restore(FILENAME))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.filename").value(FILENAME));
        steps.verify(mysql).dump(any());
        steps.verify(mysql).restore(file);
        steps.verify(audit).record(eq(AuditAction.BACKUP), eq("backups"), isNull(), any());
        steps.verify(audit).record(eq(AuditAction.RESTORE), eq("backups"), isNull(), any());
    }

    @Test
    void restore_doesNotImportWhenSafetyBackupFails() throws Exception {
        authenticate("OWNER");
        Files.writeString(directory.resolve(FILENAME), CURRENT_DUMP);
        doThrow(new IOException("dump failed")).when(mysql).dump(any());
        mvc.perform(restore(FILENAME))
                .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
        verify(mysql).dump(any());
        verifyNoMoreInteractions(mysql);
        mvc.perform(sale()).andExpect(status().isCreated());
        try (var files = Files.list(directory)) {
            assertThat(files.noneMatch(path -> path.toString().endsWith(".partial"))).isTrue();
        }
    }

    @Test
    void restore_keepsSafetyBackupAndReportsManualRecoveryWhenBothImportsFail() throws Exception {
        authenticate("OWNER");
        Path source = Files.writeString(directory.resolve(FILENAME), CURRENT_DUMP);
        stubDump();
        doThrow(new IOException("import failed")).when(mysql).restore(any());

        var result = mvc.perform(restore(FILENAME)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andReturn().getResponse().getContentAsString();
        String message = json.readTree(result).path("message").asText();
        assertThat(message).contains("Pemulihan otomatis juga gagal");
        Path safety = directory.resolve(message.substring(message.lastIndexOf(' ') + 1));
        assertThat(safety).isNotEqualTo(source).hasContent(CURRENT_DUMP);
        var steps = inOrder(mysql, audit);
        steps.verify(mysql).dump(any());
        steps.verify(mysql).restore(source);
        steps.verify(mysql).restore(safety);
        steps.verify(audit).record(eq(AuditAction.RESTORE), eq("backups"), isNull(), eq(message));
    }

    @Test
    void restore_blocksSalesDuringSafetyBackupAndImport() throws Exception {
        authenticate("OWNER");
        Files.writeString(directory.resolve(FILENAME), CURRENT_DUMP);
        var backupStarted = new CountDownLatch(1);
        var releaseBackup = new CountDownLatch(1);
        var importStarted = new CountDownLatch(1);
        var releaseImport = new CountDownLatch(1);
        doAnswer(call -> {
            backupStarted.countDown();
            await(releaseBackup);
            Files.writeString(call.getArgument(0, Path.class), DUMP);
            return null;
        }).when(mysql).dump(any());
        doAnswer(call -> {
            importStarted.countDown();
            await(releaseImport);
            return null;
        }).when(mysql).restore(any());

        var executor = Executors.newSingleThreadExecutor();
        try {
            var restoring = executor.submit(() -> mvc.perform(restore(FILENAME)).andExpect(status().isOk()));
            await(backupStarted);
            mvc.perform(sale()).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONCURRENT_UPDATE"));
            releaseBackup.countDown();
            await(importStarted);
            mvc.perform(sale()).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("CONCURRENT_UPDATE"));
            verifyNoInteractions(sales);
            releaseImport.countDown();
            restoring.get(10, TimeUnit.SECONDS);
            mvc.perform(sale()).andExpect(status().isCreated());
            verify(sales).create(any());
        } finally {
            releaseBackup.countDown();
            releaseImport.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void restore_rejectsWhileSaleIsStillInProgress() throws Exception {
        authenticate("OWNER");
        Files.writeString(directory.resolve(FILENAME), CURRENT_DUMP);
        var saleStarted = new CountDownLatch(1);
        var releaseSale = new CountDownLatch(1);
        when(sales.create(any())).thenAnswer(call -> {
            saleStarted.countDown();
            await(releaseSale);
            return null;
        });
        var executor = Executors.newSingleThreadExecutor();
        try {
            var selling = executor.submit(() -> mvc.perform(sale()).andExpect(status().isCreated()));
            await(saleStarted);
            mvc.perform(restore(FILENAME)).andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONCURRENT_UPDATE"));
            verifyNoInteractions(mysql);
            releaseSale.countDown();
            selling.get(10, TimeUnit.SECONDS);
        } finally {
            releaseSale.countDown();
            executor.shutdownNow();
        }
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
    }

    private MockHttpServletRequestBuilder sale() {
        return post("/api/sales").header("Authorization", "Bearer test")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"tanggal":"2026-12-12T10:00:00","items":[{"productId":1,"jumlah":1,"hargaJual":18000}]}
                        """);
    }

    private void authenticate(String role) {
        @SuppressWarnings("unchecked")
        Jws<Claims> token = mock(Jws.class);
        Claims claims = mock(Claims.class);
        when(jwt.parse("test")).thenReturn(token);
        when(token.getPayload()).thenReturn(claims);
        when(claims.getSubject()).thenReturn("inventory-test");
        when(users.loadUserByUsername("inventory-test"))
                .thenReturn(User.withUsername("inventory-test").password("unused").roles(role.equals("OWNER") ? new String[]{"OWNER", "ADMIN"} : new String[]{role}).build());
    }

    private void stubDump() throws Exception {
        doAnswer(call -> {
            Files.writeString(call.getArgument(0, Path.class), DUMP);
            return null;
        }).when(mysql).dump(any());
    }

    private MockHttpServletRequestBuilder restore(String filename) {
        return post("/api/backups/restore").header("Authorization", "Bearer test")
                .contentType(MediaType.APPLICATION_JSON).content("{\"filename\":\"" + filename + "\"}");
    }
}
