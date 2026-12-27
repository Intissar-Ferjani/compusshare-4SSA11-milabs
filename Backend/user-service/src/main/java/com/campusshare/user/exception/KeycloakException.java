package com.campusshare.user.exception;

/** Keycloak est injoignable ou a refusé une opération du service. */
public class KeycloakException extends RuntimeException {

    public KeycloakException(String message, Throwable cause) {
        super(message, cause);
    }
}
