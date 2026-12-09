package tn.esprit.exchangeservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exchangeservice.entity.Conversation;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByExchangeId(UUID exchangeId);

    void deleteByExchangeId(UUID exchangeId);
}
