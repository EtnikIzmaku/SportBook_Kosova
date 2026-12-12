package com.sportbook.common.security;

public class LastAdministratorException extends RuntimeException {

    public LastAdministratorException() {
        super("The last administrator cannot be removed");
    }
}
