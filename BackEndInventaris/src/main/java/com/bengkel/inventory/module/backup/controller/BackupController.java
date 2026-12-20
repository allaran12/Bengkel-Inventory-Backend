package com.bengkel.inventory.module.backup.controller;

import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.module.backup.dto.BackupResponse;
import com.bengkel.inventory.module.backup.dto.RestoreRequest;
import com.bengkel.inventory.module.backup.service.BackupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/backups")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class BackupController {

    private final BackupService backupService;

    @PostMapping
    public ResponseEntity<ApiResponse<BackupResponse>> createBackup() {
        BackupResponse backup = backupService.createBackup();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Backup berhasil dibuat", backup));
    }

    @PostMapping("/restore")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ApiResponse<BackupResponse>> restore(@Valid @RequestBody RestoreRequest request) {
        BackupResponse result = backupService.restore(request.filename());
        return ResponseEntity.ok(ApiResponse.success("Backup berhasil dipulihkan", result));
    }
}