package com.sportbook.common.security;

public class UserAccountNotFoundException extends RuntimeException {

    public UserAccountNotFoundException(int userID) {
        super("User account not found: " + userID);
    }
}
