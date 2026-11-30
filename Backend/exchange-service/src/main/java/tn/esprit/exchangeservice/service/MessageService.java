package tn.esprit.exchangeservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.exchangeservice.dto.MessageRequest;
import tn.esprit.exchangeservice.dto.MessageResponse;
import tn.esprit.exchangeservice.entity.Conversation;
import tn.esprit.exchangeservice.entity.ExchangeRequest;
import tn.esprit.exchangeservice.entity.ExchangeStatus;
import tn.esprit.exchangeservice.entity.Message;
import tn.esprit.exchangeservice.exception.ForbiddenException;
import tn.esprit.exchangeservice.exception.ResourceNotFoundException;
import tn.esprit.exchangeservice.mapper.MessageMapper;
import tn.esprit.exchangeservice.repository.ConversationRepository;
import tn.esprit.exchangeservice.repository.ExchangeRequestRepository;
import tn.esprit.exchangeservice.repository.MessageRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {

    private final ExchangeRequestRepository exchangeRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final MessageMapper mapper;

    @Transactional(readOnly = true)
    public List<MessageResponse> list(UUID exchangeId, UUID userId) {
        findParticipantExchange(exchangeId, userId);
        Conversation conversation = findConversation(exchangeId);
        return messageRepository.findByConversationIdOrderBySentAtAsc(conversation.getId())
                .stream().map(mapper::toResponse).toList();
    }

    public MessageResponse send(UUID exchangeId, UUID userId, MessageRequest dto) {
        ExchangeRequest exchange = findParticipantExchange(exchangeId, userId);
        if (exchange.getStatus() == ExchangeStatus.DONE || exchange.getStatus() == ExchangeStatus.CANCELLED) {
            throw new IllegalStateException("The conversation is closed (exchange is " + exchange.getStatus() + ")");
        }
        Conversation conversation = findConversation(exchangeId);
        Message message = new Message(userId, dto.content());
        conversation.addMessage(message);
        return mapper.toResponse(messageRepository.save(message));
    }

    /** Only the sender can edit a message. */
    public MessageResponse update(UUID exchangeId, UUID messageId, UUID userId, MessageRequest dto) {
        findParticipantExchange(exchangeId, userId);
        Message message = findMessage(exchangeId, messageId);
        if (!message.getSenderId().equals(userId)) {
            throw new ForbiddenException("Only the sender can edit this message");
        }
        message.setContent(dto.content());
        return mapper.toResponse(message);
    }

    /** Only the sender can delete a message. */
    public void delete(UUID exchangeId, UUID messageId, UUID userId) {
        findParticipantExchange(exchangeId, userId);
        Message message = findMessage(exchangeId, messageId);
        if (!message.getSenderId().equals(userId)) {
            throw new ForbiddenException("Only the sender can delete this message");
        }
        messageRepository.delete(message);
    }

    // ---------- helpers ----------

    private ExchangeRequest findParticipantExchange(UUID exchangeId, UUID userId) {
        ExchangeRequest exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange not found: " + exchangeId));
        if (!exchange.isParticipant(userId)) {
            throw new ForbiddenException("You are not a participant of this exchange");
        }
        return exchange;
    }

    private Conversation findConversation(UUID exchangeId) {
        return conversationRepository.findByExchangeId(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found for exchange " + exchangeId));
    }

    private Message findMessage(UUID exchangeId, UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found: " + messageId));
        if (!message.getConversation().getExchangeId().equals(exchangeId)) {
            throw new ResourceNotFoundException("Message " + messageId + " does not belong to exchange " + exchangeId);
        }
        return message;
    }
}
