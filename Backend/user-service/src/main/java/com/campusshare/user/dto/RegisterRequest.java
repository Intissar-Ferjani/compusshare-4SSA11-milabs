package com.campusshare.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank @Email @Size(max = 255)
        String email,

        @NotBlank @Size(min = 8)
        String password,

        @NotBlank @Size(max = 255)
        String firstName,

        @NotBlank @Size(max = 255)
        String lastName,

        @NotBlank @Size(max = 255)
        String university,

        @NotBlank @Size(max = 255)
        String field,

        @NotBlank @Size(max = 255)
        String level
) {}
