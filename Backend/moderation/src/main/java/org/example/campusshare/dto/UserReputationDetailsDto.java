package org.example.campusshare.dto;

import java.util.List;

public record UserReputationDetailsDto(
        Long userId,
        String email,
        String role,
        Boolean verified,
        Boolean active,
        Double averageRating,
        Integer reviewCount,
        List<String> badges,
        long reportsCount
) {
}
