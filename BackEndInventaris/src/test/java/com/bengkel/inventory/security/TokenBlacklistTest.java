package com.bengkel.inventory.security;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenBlacklistTest {

    @TempDir
    Path tempDirectory;

    @Test
    void blacklistedToken_remainsBlacklistedAfterReload() {
        Path storageFile = tempDirectory.resolve("token-blacklist.txt");
        String tokenId = "test-jti";
        TokenBlacklist firstInstance = new TokenBlacklist(storageFile);
        firstInstance.blacklist(tokenId, Instant.now().plus(1, ChronoUnit.HOURS));

        TokenBlacklist restartedInstance = new TokenBlacklist(storageFile);

        assertTrue(restartedInstance.isBlacklisted(tokenId));
        assertFalse(restartedInstance.isBlacklisted("another-jti"));
    }
}
