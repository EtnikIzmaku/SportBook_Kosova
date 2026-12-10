package com.sportbook.common.security;

import java.util.Set;

public record User(int userID, Set<String> roles) {

    public static final String PLAYER = "PLAYER";
    public static final String OWNER = "OWNER";
    public static final String ADMIN = "ADMIN";

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
