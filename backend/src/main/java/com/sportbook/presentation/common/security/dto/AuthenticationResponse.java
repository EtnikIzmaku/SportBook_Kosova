package com.sportbook.presentation.common.security.dto;

import com.sportbook.common.security.AuthenticationSession;
import java.util.Set;

public record AuthenticationResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        int userID,
        Set<String> roles) {

    public static AuthenticationResponse from(AuthenticationSession session) {
        return new AuthenticationResponse(
                session.accessToken(),
                "Bearer",
                session.expiresInSeconds(),
                session.user().userID(),
                session.user().roles());
    }
}
