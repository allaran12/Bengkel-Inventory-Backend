package com.bengkel.inventory.module.audit.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.module.audit.entity.AuditLog;
import com.bengkel.inventory.module.audit.repository.AuditLogRepository;
import com.bengkel.inventory.module.user.entity.User;
import com.bengkel.inventory.module.user.repository.UserRepository;
import com.bengkel.inventory.security.CurrentUserProvider;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional
    public void record(AuditAction action, String entity, Long entityId, String description) {
        recordEntry(currentUserProvider.getCurrentUser(), action, entity, entityId, description);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordLoginFailed(User user, String username) {
        User auditUser = user == null ? null : userRepository.getReferenceById(user.getId());
        recordEntry(auditUser, AuditAction.LOGIN_FAILED, "users", user == null ? null : user.getId(),
                "Login gagal untuk username: " + username);
    }

    @Override
    @Transactional
    public void recordLoginSucceeded(User user) {
        User auditUser = userRepository.getReferenceById(user.getId());
        recordEntry(auditUser, AuditAction.LOGIN_SUCCESS, "users", user.getId(), "Login berhasil");
    }

    @Override
    @Transactional
    public void recordLogout(User user) {
        User auditUser = userRepository.getReferenceById(user.getId());
        recordEntry(auditUser, AuditAction.LOGOUT, "users", user.getId(), "Logout berhasil");
    }

    private void recordEntry(User user, AuditAction action, String entity, Long entityId, String description) {
        auditLogRepository.save(new AuditLog(user, action, entity, entityId, LocalDateTime.now(), description));
    }
}
