package com.campusshare.user.exception;

/** Le dernier ADMIN actif doit garder son compte et son rôle. */
public class LastAdminException extends RuntimeException {

    public LastAdminException() {
        super("Opération impossible : c'est le dernier administrateur actif");
    }
}
