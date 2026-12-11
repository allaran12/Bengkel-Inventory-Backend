package com.bengkel.inventory.module.backup.dto;

import java.time.Instant;

public record BackupResponse(
    String filename,
    long sizeBytes,
    Instant createdAt
) {}
