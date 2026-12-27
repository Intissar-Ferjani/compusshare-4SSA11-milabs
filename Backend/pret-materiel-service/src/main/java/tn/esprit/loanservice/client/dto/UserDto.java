package tn.esprit.loanservice.client.dto;

/** Compte renvoyé par user-service : GET /api/users/{id}. */
public record UserDto(Long id, String email, boolean verified, boolean active) {}
