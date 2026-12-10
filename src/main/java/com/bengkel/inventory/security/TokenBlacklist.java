package com.bengkel.inventory.security;

import java.time.Instant;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TokenBlacklist {

    private final Path storageFile;
    private Map<String, Instant> expirations;

    @Autowired
    public TokenBlacklist(@Value("${app.jwt.blacklist-file:./logs/token-blacklist.txt}") String storageFile) {
        this(Path.of(storageFile));
    }

    TokenBlacklist(Path storageFile) {
        this.storageFile = storageFile.toAbsolutePath().normalize();
        this.expirations = load();
    }

    public synchronized void blacklist(String tokenId, Instant expiresAt) {
        if (tokenId == null || tokenId.isBlank() || expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            return;
        }
        Map<String, Instant> updated = activeEntries();
        updated.put(tokenId, expiresAt);
        persist(updated);
        expirations = updated;
    }

    public synchronized boolean isBlacklisted(String tokenId) {
        if (tokenId == null) {
            return false;
        }
        Instant expiresAt = expirations.get(tokenId);
        if (expiresAt != null && expiresAt.isAfter(Instant.now())) {
            return true;
        }
        if (expiresAt != null) {
            Map<String, Instant> updated = activeEntries();
            persist(updated);
            expirations = updated;
        }
        return false;
    }

    private Map<String, Instant> load() {
        Map<String, Instant> loaded = new HashMap<>();
        if (!Files.exists(storageFile)) {
            return loaded;
        }
        try {
            for (String line : Files.readAllLines(storageFile, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\\t", -1);
                if (fields.length != 2 || fields[0].isBlank()) {
                    throw new IllegalStateException("Format token blacklist tidak valid");
                }
                loaded.put(fields[0], Instant.parse(fields[1]));
            }
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Token blacklist tidak dapat dibaca", exception);
        }
        Map<String, Instant> active = activeEntries(loaded);
        if (!active.equals(loaded)) {
            persist(active);
        }
        return active;
    }

    private Map<String, Instant> activeEntries() {
        return activeEntries(expirations);
    }

    private Map<String, Instant> activeEntries(Map<String, Instant> source) {
        Instant now = Instant.now();
        Map<String, Instant> active = new HashMap<>();
        source.forEach((tokenId, expiresAt) -> {
            if (expiresAt.isAfter(now)) {
                active.put(tokenId, expiresAt);
            }
        });
        return active;
    }

    private void persist(Map<String, Instant> entries) {
        Path parent = storageFile.getParent();
        Path temporaryFile = null;
        try {
            Files.createDirectories(parent);
            temporaryFile = Files.createTempFile(parent, "token-blacklist-", ".tmp");
            StringBuilder contents = new StringBuilder();
            entries.forEach((tokenId, expiresAt) -> contents.append(tokenId).append('\t').append(expiresAt).append('\n'));
            byte[] bytes = contents.toString().getBytes(StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(temporaryFile, StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) {
                    channel.write(buffer);
                }
                channel.force(true);
            }
            try {
                Files.move(temporaryFile, storageFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Token blacklist tidak dapat disimpan", exception);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException exception) {
                    System.getLogger(TokenBlacklist.class.getName()).log(System.Logger.Level.WARNING,
                            "File sementara token blacklist tidak dapat dihapus", exception);
                }
            }
        }
    }
}
