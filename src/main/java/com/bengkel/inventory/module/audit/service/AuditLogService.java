package com.bengkel.inventory.module.audit.service;

import com.bengkel.inventory.common.enums.AuditAction;
import com.bengkel.inventory.module.user.entity.User;

public interface AuditLogService {

    void record(AuditAction action, String entity, Long entityId, String description);

    void recordLoginSucceeded(User user);

    void recordLoginFailed(User user, String username);

    void recordLogout(User user);
}
