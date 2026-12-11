package com.campusshare.user.dto;

import com.campusshare.user.entity.Role;

public record AuthResponse(

        String token,
        String email,
        Role role
) {}
