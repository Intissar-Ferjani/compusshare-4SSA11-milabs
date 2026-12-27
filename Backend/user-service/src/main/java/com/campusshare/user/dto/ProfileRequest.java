package com.campusshare.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(

        @NotBlank @Size(max = 255)
        String firstName,

        @NotBlank @Size(max = 255)
        String lastName,

        @NotBlank @Size(max = 255)
        String university,

        @NotBlank @Size(max = 255)
        String field,

        @NotBlank @Size(max = 255)
        String level,

        @Size(max = 1000)
        String bio
) {}
