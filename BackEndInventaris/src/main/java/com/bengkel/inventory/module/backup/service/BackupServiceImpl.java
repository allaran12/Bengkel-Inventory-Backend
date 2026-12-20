package com.bengkel.inventory.module.backup.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.config.AppProperties;
import com.bengkel.inventory.exception.BusinessException;
import com.bengkel.inventory.exception.ErrorCode;
import com.bengkel.inventory.exception.ResourceNotFoundException;
import com.bengkel.inventory.module.audit.service.AuditLogService;
import com.bengkel.inventory.module.backup.dto.BackupResponse;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BackupServiceImpl implements BackupService {
    private static final long MAX_BACKUP_BYTES = 1024L * 1024 * 1024;
    static final String SCHEMA_MARKER = "-- Bengkel Inventory schema V5";
    private static final int MARKER_WINDOW = 1024;
    private static final Pattern FILENAME = Pattern.compile("bengkel_inventory_[0-9]{8}_[0-9]{6}\\.sql");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("uuuuMMdd_HHmmss");
    private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

    private final ReentrantLock operation = new ReentrantLock();
    private final Path directory;
    private final MysqlBackupProcess mysql;
    private final AuditLogService auditLog;

    BackupServiceImpl(AppProperties properties, MysqlBackupProcess mysql, AuditLogService auditLog) {
        this.directory = Path.of(properties.backup().directory()).toAbsolutePath().normalize();
        this.mysql = mysql;
        this.auditLog = auditLog;
    }

    @Override
    public BackupResponse createBackup() {
        startOperation();
        try {
            BackupResponse backup = createBackupFile();
            record(AuditAction.BACKUP, "Cadangan dibuat: " + backup.filename());
            return backup;
        } finally {
            operation.unlock();
        }
    }

    @Override
    public BackupResponse restore(String filename) {
        if (filename == null || !FILENAME.matcher(filename).matches()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Nama file cadangan tidak valid");
        }
        startOperation();
        try {
            Path source = directory.resolve(filename);
            if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) {
                throw new ResourceNotFoundException("File cadangan tidak ditemukan");
            }
            BackupResponse selected = readBackup(source);
            validateDump(source, selected.sizeBytes());
            BackupResponse safety = createBackupFile();
            String safetyMessage = "Cadangan pengaman dibuat sebelum pemulihan: " + safety.filename();
            try {
                mysql.restore(source);
            } catch (IOException | InterruptedException exception) {
                throw recoverFromFailedRestore(safety, safetyMessage, exception);
            }
            // The import replaces audit_logs too, so record both events after it finishes.
            record(AuditAction.BACKUP, safetyMessage);
            record(AuditAction.RESTORE, "Pemulihan berhasil dari " + filename + ", cadangan pengaman " + safety.filename());
            return selected;
        } finally {
            operation.unlock();
        }
    }

    private BusinessException recoverFromFailedRestore(BackupResponse safety, String safetyMessage,
            Exception importFailure) {
        String result;
        boolean interrupted = importFailure instanceof InterruptedException;
        try {
            mysql.restore(directory.resolve(safety.filename()));
            result = "Database dikembalikan ke keadaan sebelum pemulihan";
        } catch (IOException | InterruptedException recoveryFailure) {
            interrupted |= recoveryFailure instanceof InterruptedException;
            log.error("Pemulihan dari cadangan pengaman {} gagal ({})", safety.filename(), recoveryFailure.getMessage());
            result = "Pemulihan otomatis juga gagal. Hentikan penggunaan dan lakukan pemulihan manual";
        }
        try {
            log.info("BACKUP {}", safetyMessage);
            tryRecord(AuditAction.BACKUP, safetyMessage);
            String message = "Pemulihan gagal. " + result + ". Cadangan pengaman: " + safety.filename();
            return processFailure(AuditAction.RESTORE, message, importFailure);
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void startOperation() {
        if (!operation.tryLock()) {
            throw new BusinessException(ErrorCode.CONCURRENT_UPDATE, "Cadangan atau pemulihan sedang berlangsung");
        }
    }

    private BackupResponse createBackupFile() {
        try {
            return writeBackup();
        } catch (IOException | InterruptedException exception) {
            throw processFailure(AuditAction.BACKUP, "Cadangan tidak berhasil dibuat", exception);
        }
    }

    private BackupResponse writeBackup() throws IOException, InterruptedException {
        Files.createDirectories(directory);
        Path partial = Files.createTempFile(directory, ".inventory-", ".partial");
        try {
            mysql.dump(partial);
            Files.writeString(partial, "\n" + SCHEMA_MARKER + "\n", java.nio.file.StandardOpenOption.APPEND);
            long size = Files.size(partial);
            validateDump(partial, size);
            Instant createdAt = Files.getLastModifiedTime(partial).toInstant();
            LocalDateTime stamp = LocalDateTime.ofInstant(createdAt, JAKARTA);
            Path target = directory.resolve("bengkel_inventory_" + STAMP.format(stamp) + ".sql");
            while (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                stamp = stamp.plusSeconds(1);
                target = directory.resolve("bengkel_inventory_" + STAMP.format(stamp) + ".sql");
            }
            Files.move(partial, target);
            return new BackupResponse(target.getFileName().toString(), size, createdAt);
        } finally {
            Files.deleteIfExists(partial);
        }
    }

    private void validateDump(Path file, long size) {
        if (size == 0 || size > MAX_BACKUP_BYTES) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Ukuran file cadangan harus antara 1 byte dan 1 GiB");
        }
        try (var channel = Files.newByteChannel(file, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer buffer = ByteBuffer.allocate((int) Math.min(MARKER_WINDOW, size));
            while (buffer.hasRemaining() && channel.read(buffer) > 0) {
                // Jendela pendek untuk memeriksa penanda awal.
            }
            String header = new String(buffer.array(), 0, buffer.position(), StandardCharsets.UTF_8);
            channel.position(Math.max(0, size - MARKER_WINDOW));
            buffer.clear();
            while (buffer.hasRemaining() && channel.read(buffer) > 0) {
                // Jendela pendek untuk memeriksa penanda akhir.
            }
            String trailer = new String(buffer.array(), 0, buffer.position(), StandardCharsets.UTF_8);
            if ((!header.startsWith("-- MySQL dump") && !header.startsWith("-- MariaDB dump"))
                    || !trailer.lines().anyMatch(line -> line.startsWith("-- Dump completed on "))) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR, "File cadangan MySQL tidak lengkap atau tidak valid");
            }
            if (!trailer.lines().anyMatch(SCHEMA_MARKER::equals)) {
                throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                        "Versi cadangan berbeda. Pulihkan dan migrasikan di database terpisah dahulu.");
            }
        } catch (IOException exception) {
            throw processFailure(AuditAction.RESTORE, "File cadangan tidak dapat dibaca", exception);
        }
    }

    private BackupResponse readBackup(Path source) {
        try {
            var attributes = Files.readAttributes(source, BasicFileAttributes.class,
                    LinkOption.NOFOLLOW_LINKS);
            if (!attributes.isRegularFile()) {
                throw new ResourceNotFoundException("File cadangan tidak ditemukan");
            }
            return new BackupResponse(source.getFileName().toString(), attributes.size(),
                    attributes.lastModifiedTime().toInstant());
        } catch (IOException exception) {
            throw processFailure(AuditAction.RESTORE, "File cadangan tidak dapat dibaca", exception);
        }
    }

    private void record(AuditAction action, String message) {
        log.info("{} {}", action, message);
        if (!tryRecord(action, message)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, message + ". Catatan audit gagal disimpan.");
        }
    }

    private boolean tryRecord(AuditAction action, String message) {
        try {
            auditLog.record(action, "backups", null, message);
            return true;
        } catch (RuntimeException exception) {
            log.error("Audit {} gagal disimpan", action);
            return false;
        }
    }

    private BusinessException processFailure(AuditAction action, String message, Exception exception) {
        log.warn("{} gagal: {} ({})", action, message, exception.getMessage());
        tryRecord(action, message);
        if (exception instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
        return new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }
}
