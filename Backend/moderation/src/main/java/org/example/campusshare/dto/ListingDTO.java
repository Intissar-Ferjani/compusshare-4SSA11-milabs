package org.example.campusshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les informations de listing reçues via OpenFeign
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListingDTO {
    private Long id;
    private String name;
    private String description;
    private Boolean available;
    private Long ownerId;
}
