package com.common.security.model;

/**
 * Enum representing user actions that should be audited.
 */
public enum AuditAction {
    USER_LOGIN,
    USER_LOGOUT,
    USER_CREATE,
    USER_UPDATE,
    USER_DELETE,
    ROLE_CREATE,
    ROLE_UPDATE,
    ROLE_DELETE,
    PERMISSION_CREATE,
    PERMISSION_UPDATE,
    PERMISSION_DELETE,
    MFA_VERIFICATION,
    PASSWORD_RESET,
    SESSION_CREATED,
    SESSION_INVALIDATED
}

