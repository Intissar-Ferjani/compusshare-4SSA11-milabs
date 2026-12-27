package org.example.campusshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long exchangeId;

    @NotNull(message = "authorId est obligatoire.")
    private Long authorId;

    @NotNull(message = "targetId est obligatoire.")
    private Long targetId;

    @Min(value = 1, message = "La note doit être >= 1.")
    @Max(value = 5, message = "La note doit être <= 5.")
    private int rating;
    private String comment;
    
    private LocalDateTime createdAt;
    
    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}