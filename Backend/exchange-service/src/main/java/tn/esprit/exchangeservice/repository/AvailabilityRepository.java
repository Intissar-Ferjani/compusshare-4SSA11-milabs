package tn.esprit.exchangeservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exchangeservice.entity.Availability;

import java.util.List;
import java.util.UUID;

public interface AvailabilityRepository extends JpaRepository<Availability, UUID> {

    List<Availability> findByUserId(UUID userId);
}
