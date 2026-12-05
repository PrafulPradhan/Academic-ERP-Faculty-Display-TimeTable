package com.iiitb.erp.dto;

public record AuthStatusResponse(
    boolean oauthConfigured,
    String googleLoginUrl
) {}
