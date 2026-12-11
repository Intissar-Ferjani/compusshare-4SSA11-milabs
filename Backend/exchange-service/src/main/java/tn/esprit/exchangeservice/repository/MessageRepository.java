package tn.esprit.exchangeservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.exchangeservice.entity.Message;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findByConversationIdOrderBySentAtAsc(UUID conversationId);
}
