package org.example.campusshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_badges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserBadge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "userId est obligatoire.")
    @Column(nullable = false)
    private Long userId;
    
    @NotNull(message = "badgeId est obligatoire.")
    @Column(nullable = false)
    private Long badgeId;
    
    @Column(nullable = false)
    private LocalDateTime awardedAt;
    
    @PrePersist
    public void prePersist() {
        if (awardedAt == null) {
            awardedAt = LocalDateTime.now();
        }
    }
}
