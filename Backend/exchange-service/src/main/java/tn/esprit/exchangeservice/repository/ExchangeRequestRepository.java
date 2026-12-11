package tn.esprit.exchangeservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exchangeservice.entity.ExchangeRequest;
import tn.esprit.exchangeservice.entity.ExchangeStatus;

import java.util.List;
import java.util.UUID;

public interface ExchangeRequestRepository extends JpaRepository<ExchangeRequest, UUID> {

    List<ExchangeRequest> findByRequesterIdOrProviderIdOrderByCreatedAtDesc(UUID requesterId, UUID providerId);

    List<ExchangeRequest> findByStatusOrderByCreatedAtDesc(ExchangeStatus status);

    List<ExchangeRequest> findAllByOrderByCreatedAtDesc();
}
