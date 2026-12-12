package com.bengkel.inventory.config;

import com.bengkel.inventory.common.response.ErrorResponse;
import com.bengkel.inventory.exception.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

final class RestoreGate extends OncePerRequestFilter {
    private static final String BUSY = "Pemulihan database sedang berlangsung. Coba lagi setelah selesai.";
    private static final PathPatternRequestMatcher API = PathPatternRequestMatcher.withDefaults().matcher("/api/**");
    private static final PathPatternRequestMatcher RESTORE =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/api/backups/restore");

    private final ReentrantReadWriteLock access = new ReentrantReadWriteLock();
    private final ObjectMapper mapper;

    RestoreGate(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !API.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // Restore takes the exclusive lock before JWT reads the database and holds it through the final audit.
        boolean restore = RESTORE.matches(request);
        Lock lease = restore ? access.writeLock() : access.readLock();
        if (!lease.tryLock()) {
            ErrorCode code = ErrorCode.CONCURRENT_UPDATE;
            int status = code.status().value();
            String message = restore && !access.isWriteLocked()
                    ? "Permintaan lain masih berjalan. Coba lagi setelah selesai." : BUSY;
            response.setStatus(status);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            mapper.writeValue(response.getOutputStream(), new ErrorResponse(Instant.now(), status,
                    code.name(), message, List.of()));
            return;
        }
        try {
            chain.doFilter(request, response);
        } finally {
            lease.unlock();
        }
    }
}
