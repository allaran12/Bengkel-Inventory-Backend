package com.bengkel.inventory.config;

import java.io.Console;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OwnerBootstrap implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public OwnerBootstrap(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String hash = System.getenv("BENGKEL_OWNER_PASSWORD_HASH");
        if (hash == null && !args.containsOption("setup-owner")) return;
        if (jdbc.queryForObject("""
                SELECT COUNT(*) FROM users u JOIN roles r ON r.id=u.role_id WHERE r.nama_role='OWNER'
                """, Integer.class) > 0) return;
        if (hash == null) hash = prompt();
        if (!hash.matches("[$]2[aby][$]1[012][$][./A-Za-z0-9]{53}")) {
            throw new IllegalStateException("Hash BCrypt untuk Owner tidak valid");
        }
        jdbc.update("""
                INSERT INTO users (username, password_hash, role_id, status)
                SELECT 'owner', ?, id, 'ACTIVE' FROM roles WHERE nama_role='OWNER'
                """, hash);
    }

    private String prompt() {
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Jalankan --setup-owner langsung di Terminal.");
        char[] first = console.readPassword("Kata sandi baru untuk owner (minimal 12 karakter) > ");
        char[] second = console.readPassword("Ulangi kata sandi > ");
        try {
            if (first == null || first.length < 12
                    || CharBuffer.wrap(first).chars().allMatch(Character::isWhitespace)
                    || StandardCharsets.UTF_8.encode(CharBuffer.wrap(first)).remaining() > 72
                    || !Arrays.equals(first, second)) {
                throw new IllegalStateException("Kata sandi harus sama, minimal 12 karakter dan maksimal 72 byte.");
            }
            return encoder.encode(CharBuffer.wrap(first));
        } finally {
            if (first != null) Arrays.fill(first, ' ');
            if (second != null) Arrays.fill(second, ' ');
        }
    }
}
