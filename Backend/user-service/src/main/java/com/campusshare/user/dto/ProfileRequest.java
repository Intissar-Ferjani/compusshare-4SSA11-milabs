package com.campusshare.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(

        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotBlank
        String university,

        @NotBlank
        String field,

        @NotBlank
        String level,

        @Size(max = 1000)
        String bio
) {}
