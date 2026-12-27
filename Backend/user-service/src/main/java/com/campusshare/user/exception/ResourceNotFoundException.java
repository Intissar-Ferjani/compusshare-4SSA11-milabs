package com.campusshare.user.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super(resource + " introuvable pour l'identifiant : " + id);
    }
}
