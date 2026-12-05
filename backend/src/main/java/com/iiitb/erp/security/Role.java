package com.iiitb.erp.security;

/**
 * Supported RBAC roles for the Academic ERP Faculty Timetable application.
 * Stored as VARCHAR in user_accounts.role and mapped to Spring Security authorities
 * ROLE_ADMIN and ROLE_FACULTY.
 */
public enum Role {
    ADMIN,
    FACULTY
}
