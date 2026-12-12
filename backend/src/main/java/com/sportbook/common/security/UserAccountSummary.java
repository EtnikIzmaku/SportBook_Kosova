package com.sportbook.common.security;

import java.util.Set;

public record UserAccountSummary(int userID, String fullName, String email, Set<String> roles) {

    public UserAccountSummary {
        roles = Set.copyOf(roles);
    }
}
