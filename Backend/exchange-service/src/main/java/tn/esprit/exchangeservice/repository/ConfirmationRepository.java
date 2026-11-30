package tn.esprit.exchangeservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exchangeservice.entity.Confirmation;

import java.util.UUID;

public interface ConfirmationRepository extends JpaRepository<Confirmation, UUID> {
}
