package com.bengkel.inventory.module.backup.service;

import com.bengkel.inventory.module.backup.dto.BackupResponse;

public interface BackupService {
    BackupResponse createBackup();
    BackupResponse restore(String filename);
}
