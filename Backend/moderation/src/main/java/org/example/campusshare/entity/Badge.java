package org.example.campusshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "badges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Badge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Le nom du badge est obligatoire.")
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column
    private String description;
    
    @NotNull(message = "Le seuil (threshold) est obligatoire.")
    @Min(value = 0, message = "Le seuil doit être >= 0.")
    @Column(nullable = false)
    private Integer threshold;
}
