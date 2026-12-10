package com.bengkel.inventory.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Backup backup) {

    public record Jwt(String secret, long expirationMinutes) {
    }

    public record Backup(String directory, String mysqldumpPath, String mysqlPath) {
    }
}
