package com.sportbook.presentation.common.security.dto;

import com.sportbook.common.security.UserAccountSummary;
import java.util.Set;

public record UserRolesResponse(int userID, String fullName, String email, Set<String> roles) {

    public static UserRolesResponse from(UserAccountSummary account) {
        return new UserRolesResponse(account.userID(), account.fullName(), account.email(), account.roles());
    }
}
