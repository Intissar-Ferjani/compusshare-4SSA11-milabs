package com.campusshare.user.exception;

public class EmailNotVerifiedException extends RuntimeException {

    public EmailNotVerifiedException() {
        super("Adresse email non vérifiée : consultez votre boîte de réception");
    }
}
