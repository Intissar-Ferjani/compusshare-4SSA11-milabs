package tn.esprit.exchangeservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.exchangeservice.client.CatalogueClient;
import tn.esprit.exchangeservice.client.CreditClient;
import tn.esprit.exchangeservice.client.UserClient;
import tn.esprit.exchangeservice.client.dto.HoldCreateRequest;
import tn.esprit.exchangeservice.client.dto.ListingDto;
import tn.esprit.exchangeservice.client.dto.UserDto;
import tn.esprit.exchangeservice.dto.ExchangeCreateRequest;
import tn.esprit.exchangeservice.dto.ExchangeResponse;
import tn.esprit.exchangeservice.dto.ExchangeUpdateRequest;
import tn.esprit.exchangeservice.entity.Confirmation;
import tn.esprit.exchangeservice.entity.Conversation;
import tn.esprit.exchangeservice.entity.ExchangeRequest;
import tn.esprit.exchangeservice.entity.ExchangeStatus;
import tn.esprit.exchangeservice.exception.BadRequestException;
import tn.esprit.exchangeservice.exception.ForbiddenException;
import tn.esprit.exchangeservice.exception.ResourceNotFoundException;
import tn.esprit.exchangeservice.mapper.ExchangeMapper;
import tn.esprit.exchangeservice.producer.ExchangeProducer;
import tn.esprit.exchangeservice.repository.ConfirmationRepository;
import tn.esprit.exchangeservice.repository.ConversationRepository;
import tn.esprit.exchangeservice.repository.ExchangeRequestRepository;
import tn.esprit.exchangeservice.producer.ExchangeProducer;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ExchangeService {

    private final ExchangeRequestRepository exchangeRepository;
    private final ConversationRepository conversationRepository;
    private final ConfirmationRepository confirmationRepository;
    private final ExchangeMapper mapper;
    private final ExchangeProducer exchangeProducer;
    private final CatalogueClient catalogueClient;
    private final CreditClient creditClient;
    private final UserClient userClient;
    private final ExchangeProducer exchangeProducer;


    // TODO (integration phase): before saving, call Catalogue (GET /api/listings/{id})
    // and Credits (POST /api/wallets/holds) with OpenFeign, then publish ExchangeRequested.
    public ExchangeResponse create(ExchangeCreateRequest dto, UUID requesterId) {
        if (requesterId.equals(dto.providerId())) {
            throw new BadRequestException("Requester and provider must be different users");
        }

        validateActiveUser(requesterId, "Requester");
        validateActiveUser(dto.providerId(), "Provider");

        ListingDto listing = catalogueClient.getListingById(dto.listingId());
        if (!"AVAILABLE".equals(listing.status())) {
            throw new IllegalStateException("Listing is not available (status: " + listing.status() + ")");
        }


        // 3. Sauvegarde en MySQL
        ExchangeRequest saved = exchangeRepository.save(mapper.toEntity(dto, requesterId));
        conversationRepository.save(new Conversation(saved.getId()));
        Confirmation confirmation = confirmationRepository.save(new Confirmation(saved.getId()));

        // 4. Construction d'un message simple
        String message = "Nouvelle demande d'échange (" + saved.getType() + ") pour l'offre "
                + saved.getListingId() + " : exchangeId=" + saved.getId()
                + ", requesterId=" + saved.getRequesterId()
                + ", providerId=" + saved.getProviderId();

        // 5. Publication asynchrone dans RabbitMQ
        exchangeProducer.envoyerNotification(message);


        if (saved.getCreditAmount() > 0) {
            creditClient.createHold(new HoldCreateRequest(saved.getId(), requesterId, saved.getCreditAmount()));
        }

        exchangeProducer.publishRequested(saved);

        return mapper.toResponse(saved, confirmation);
    }

    @Transactional(readOnly = true)
    public ExchangeResponse getById(UUID id, UUID userId) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        return toResponse(exchange);
    }

    /** Admin / debug listing, optionally filtered by status. */
    @Transactional(readOnly = true)
    public List<ExchangeResponse> findAll(ExchangeStatus status) {
        List<ExchangeRequest> list = status == null
                ? exchangeRepository.findAllByOrderByCreatedAtDesc()
                : exchangeRepository.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ExchangeResponse> findMine(UUID userId) {
        return exchangeRepository.findByRequesterIdOrProviderIdOrderByCreatedAtDesc(userId, userId)
                .stream().map(this::toResponse).toList();
    }

    /** Only the requester can edit a request, and only while it is PENDING. */
    public ExchangeResponse update(UUID id, UUID userId, ExchangeUpdateRequest dto) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        if (!exchange.getRequesterId().equals(userId)) {
            throw new ForbiddenException("Only the requester can update this exchange");
        }
        if (exchange.getStatus() != ExchangeStatus.PENDING) {
            throw new IllegalStateException("Only a PENDING exchange can be updated (current: " + exchange.getStatus() + ")");
        }
        if (dto.proposedSlot() != null) exchange.setProposedSlot(dto.proposedSlot());
        if (dto.urgent() != null) exchange.setUrgent(dto.urgent());
        if (dto.creditAmount() != null) exchange.setCreditAmount(dto.creditAmount());
        return toResponse(exchange);
    }

    /** Provider accepts: PENDING -> ACCEPTED. */
    // TODO: publish ExchangeAccepted
    public ExchangeResponse accept(UUID id, UUID userId) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        if (!exchange.getProviderId().equals(userId)) {
            throw new ForbiddenException("Only the provider can accept this exchange");
        }
        exchange.accept();
        exchangeProducer.publishAccepted(exchange);
        return toResponse(exchange);
    }

    /** Each party confirms; when both did, the exchange becomes DONE. */
    // TODO: publish ExchangeConfirmed when the exchange becomes DONE
    public ExchangeResponse confirm(UUID id, UUID userId) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        if (exchange.getStatus() != ExchangeStatus.ACCEPTED) {
            throw new IllegalStateException("Only an ACCEPTED exchange can be confirmed (current: " + exchange.getStatus() + ")");
        }
        Confirmation confirmation = confirmationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Confirmation not found for exchange " + id));
        confirmation.confirm(userId, exchange.getRequesterId(), exchange.getProviderId());
        if (confirmation.isComplete()) {
            exchange.complete();
            exchangeProducer.publishConfirmed(exchange); // only when DONE
        }
        return mapper.toResponse(exchange, confirmation);
    }

    // TODO: publish ExchangeCancelled so Credits releases the held credits
    public ExchangeResponse cancel(UUID id, UUID userId) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        exchange.cancel();
        exchangeProducer.publishCancelled(exchange);
        return toResponse(exchange);
    }

    /** Only the requester can delete, and only a PENDING or CANCELLED exchange. */
    public void delete(UUID id, UUID userId) {
        ExchangeRequest exchange = findParticipantExchange(id, userId);
        if (!exchange.getRequesterId().equals(userId)) {
            throw new ForbiddenException("Only the requester can delete this exchange");
        }
        if (exchange.getStatus() == ExchangeStatus.ACCEPTED || exchange.getStatus() == ExchangeStatus.DONE) {
            throw new IllegalStateException("An " + exchange.getStatus() + " exchange cannot be deleted, cancel it first");
        }
        conversationRepository.deleteByExchangeId(id);
        confirmationRepository.deleteById(id);
        exchangeRepository.delete(exchange);
    }

    // ---------- helpers ----------

    private void validateActiveUser(UUID userId, String roleLabel) {
        UserDto user = userClient.getUserById(userId.toString());
        if (!user.active()) {
            throw new ForbiddenException(roleLabel + " account is suspended or inactive");
        }
    }

    private ExchangeRequest findExchange(UUID id) {
        return exchangeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange not found: " + id));
    }

    private ExchangeRequest findParticipantExchange(UUID id, UUID userId) {
        ExchangeRequest exchange = findExchange(id);
        if (!exchange.isParticipant(userId)) {
            throw new ForbiddenException("You are not a participant of this exchange");
        }
        return exchange;
    }

    private ExchangeResponse toResponse(ExchangeRequest exchange) {
        Confirmation confirmation = confirmationRepository.findById(exchange.getId()).orElse(null);
        return mapper.toResponse(exchange, confirmation);
    }
}
