package org.example.campusshare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.campusshare.enums.Decision;
import java.time.LocalDateTime;

@Entity
@Table(name = "moderation_actions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModerationAction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "reportId est obligatoire.")
    @Column(nullable = false)
    private Long reportId;
    
    @NotNull(message = "adminId est obligatoire.")
    @Column(nullable = false)
    private Long adminId;
    
    @NotNull(message = "decision est obligatoire.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Decision decision;
    
    @Column(length = 1000)
    private String note;
    
    @Column(nullable = false)
    private LocalDateTime actionAt;
    
    @PrePersist
    public void prePersist() {
        if (actionAt == null) {
            actionAt = LocalDateTime.now();
        }
    }
}
