package com.sportbook.common.security;

public record AuthenticationSession(String accessToken, long expiresInSeconds, User user) {
}
