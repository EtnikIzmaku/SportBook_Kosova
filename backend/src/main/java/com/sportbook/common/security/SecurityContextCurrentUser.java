package com.sportbook.common.security;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class SecurityContextCurrentUser implements CurrentUser {

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("An authenticated user is required");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof AuthenticatedUser authenticatedUser) {
            return authenticatedUser.toUser();
        }
        if (principal instanceof User user) {
            return user;
        }
        if (principal instanceof Jwt jwt) {
            return userFromJwt(jwt);
        }

        throw new AccessDeniedException("The authenticated principal is not a SportBook user");
    }

    private User userFromJwt(Jwt jwt) {
        Object userIDClaim = jwt.getClaims().get("userID");
        Object rolesClaim = jwt.getClaims().get("roles");
        if (!(userIDClaim instanceof Number userID) || userID.intValue() <= 0
                || !(rolesClaim instanceof Collection<?> roleValues)) {
            throw new AccessDeniedException("The token does not contain a valid SportBook user");
        }

        Set<String> roles = roleValues.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .collect(Collectors.toUnmodifiableSet());
        if (roles.isEmpty()) {
            throw new AccessDeniedException("The token does not contain user roles");
        }
        return new User(userID.intValue(), roles);
    }
}
