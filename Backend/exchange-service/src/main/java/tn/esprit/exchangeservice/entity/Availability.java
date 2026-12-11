package tn.esprit.exchangeservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "availabilities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Reference to User/Auth (id only). */
    @Column(nullable = false)
    private UUID userId;

    // "start" and "end" are reserved words in SQL, so the columns get other names.
    @Column(name = "start_time", nullable = false)
    private LocalDateTime start;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime end;

    public boolean overlaps(LocalDateTime slot) {
        return !slot.isBefore(start) && !slot.isAfter(end);
    }
}
