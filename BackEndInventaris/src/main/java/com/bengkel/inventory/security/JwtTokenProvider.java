package com.bengkel.inventory.security;

import com.bengkel.inventory.config.AppProperties;
import com.bengkel.inventory.module.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.MalformedJwtException;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private static final String ISSUER = "bengkel-inventory";
    private final SecretKey signingKey;
    private final long expirationMinutes;

    public JwtTokenProvider(AppProperties properties) {
        String secret = properties.jwt().secret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET wajib diisi dengan secret Base64 minimal 256 bit");
        }
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET harus berisi minimal 256 bit");
        }
        this.signingKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        this.expirationMinutes = properties.jwt().expirationMinutes();
    }

    public String createToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationMinutes * 60);
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .subject(user.getUsername())
                .claim("role", user.getRole().getNamaRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public Jws<Claims> parse(String token) {
        Jws<Claims> signed = Jwts.parser().verifyWith(signingKey).requireIssuer(ISSUER)
                .build().parseSignedClaims(token);
        if (!Jwts.SIG.HS256.getId().equals(signed.getHeader().getAlgorithm())) {
            throw new MalformedJwtException("Algoritma sesi tidak didukung");
        }
        Claims claims = signed.getPayload();
        if (claims.getSubject() == null || claims.getSubject().isBlank()
                || claims.getId() == null || claims.getId().isBlank() || claims.getExpiration() == null) {
            throw new MalformedJwtException("Klaim sesi tidak lengkap");
        }
        return signed;
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}
