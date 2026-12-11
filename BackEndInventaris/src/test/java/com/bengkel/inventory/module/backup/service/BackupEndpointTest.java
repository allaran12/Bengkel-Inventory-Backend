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
import com.bengkel.inventory.security.JwtTokenProvider;
import com.bengkel.inventory.security.TokenBlacklist;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

@WebMvcTest(BackupController.class)
@Import({SecurityConfig.class, BackupServiceImpl.class})
@EnableConfigurationProperties(AppProperties.class)
@ActiveProfiles("test")
class BackupEndpointTest {
    private static final String FILENAME = "bengkel_inventory_20261212_080000.sql";

    @TempDir static Path directory;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockitoBean MysqlBackupProcess mysql;
    @MockitoBean AuditLogService audit;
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
        authenticate("ADMIN");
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
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.sizeBytes").value(9))
                .andExpect(jsonPath("$.data.createdAt").isString()).andReturn().getResponse().getContentAsString();
        String filename = json.readTree(response).path("data").path("filename").asText();
        assertThat(filename).matches("bengkel_inventory_[0-9]{8}_[0-9]{6}\\.sql");
        assertThat(directory.resolve(filename)).hasContent("SELECT 1;");
        verify(audit).record(eq(AuditAction.BACKUP), eq("backups"), isNull(), any());
    }

    @Test
    void restore_createsSafetyBackupBeforeImportAndAudits() throws Exception {
        authenticate("ADMIN");
        Path file = Files.writeString(directory.resolve(FILENAME), "SELECT 2;");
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
        authenticate("ADMIN");
        Files.writeString(directory.resolve(FILENAME), "SELECT 2;");
        doThrow(new IOException("dump failed")).when(mysql).dump(any());
        mvc.perform(restore(FILENAME))
                .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
        verify(mysql).dump(any());
        verifyNoMoreInteractions(mysql);
        try (var files = Files.list(directory)) {
            assertThat(files.noneMatch(path -> path.toString().endsWith(".partial"))).isTrue();
        }
    }

    private void authenticate(String role) {
        @SuppressWarnings("unchecked")
        Jws<Claims> token = mock(Jws.class);
        Claims claims = mock(Claims.class);
        when(jwt.parse("test")).thenReturn(token);
        when(token.getPayload()).thenReturn(claims);
        when(claims.getSubject()).thenReturn("inventory-test");
        when(users.loadUserByUsername("inventory-test"))
                .thenReturn(User.withUsername("inventory-test").password("unused").roles(role).build());
    }

    private void stubDump() throws Exception {
        doAnswer(call -> {
            Files.writeString(call.getArgument(0, Path.class), "SELECT 1;");
            return null;
        }).when(mysql).dump(any());
    }

    private MockHttpServletRequestBuilder restore(String filename) {
        return post("/api/backups/restore").header("Authorization", "Bearer test")
                .contentType(MediaType.APPLICATION_JSON).content("{\"filename\":\"" + filename + "\"}");
    }
}
