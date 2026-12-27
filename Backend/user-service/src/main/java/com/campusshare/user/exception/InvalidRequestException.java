package com.campusshare.user.exception;

/** Données bien formées mais refusées, par exemple un mot de passe actuel incorrect. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
