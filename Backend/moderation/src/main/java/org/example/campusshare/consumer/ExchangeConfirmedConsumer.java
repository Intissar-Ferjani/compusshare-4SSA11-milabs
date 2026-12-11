package org.example.campusshare.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campusshare.config.RabbitMQConfig;
import org.example.campusshare.entity.ConfirmedExchange;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.event.ExchangeConfirmedEvent;
import org.example.campusshare.repository.ConfirmedExchangeRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeConfirmedConsumer {

    private final ConfirmedExchangeRepository confirmedExchangeRepository;
    private final ReputationScoreRepository reputationScoreRepository;

    /**
     * Consomme les événements ExchangeConfirmed depuis RabbitMQ.
     * Lorsqu'un échange est confirmé :
     * 1. Enregistre l'échange confirmé (permet d'ouvrir les avis croisés)
     * 2. Initialise le ReputationScore pour les nouveaux utilisateurs
     */
    @RabbitListener(queues = RabbitMQConfig.EXCHANGE_CONFIRMED_QUEUE)
    public void handleExchangeConfirmed(ExchangeConfirmedEvent event) {
        log.info("📥 [ASYNC] Réception ExchangeConfirmedEvent : exchangeId={}, requesterId={}, providerId={}",
                event.exchangeId(), event.requesterId(), event.providerId());

        // 1. Enregistrer l'échange confirmé si pas déjà fait
        Optional<ConfirmedExchange> existing = confirmedExchangeRepository.findById(event.exchangeId());
        if (existing.isEmpty()) {
            ConfirmedExchange confirmedExchange = new ConfirmedExchange();
            confirmedExchange.setExchangeId(event.exchangeId());
            confirmedExchange.setExchangeUuid(event.exchangeUuid());
            confirmedExchange.setRequesterId(event.requesterId());
            confirmedExchange.setProviderId(event.providerId());
            confirmedExchange.setConfirmedAt(event.confirmedAt());
            confirmedExchange.setReviewOpened(true);
            confirmedExchangeRepository.save(confirmedExchange);
            log.info("✅ ConfirmedExchange enregistré : exchangeId={}", event.exchangeId());
        } else {
            log.info("ℹ️ ConfirmedExchange déjà existant : exchangeId={}", event.exchangeId());
        }

        // 2. Initialiser ReputationScore pour le requester s'il n'existe pas
        if (!reputationScoreRepository.existsById(event.requesterId())) {
            ReputationScore requesterScore = new ReputationScore();
            requesterScore.setUserId(event.requesterId());
            requesterScore.setAverageRating(0.0);
            requesterScore.setReviewCount(0);
            reputationScoreRepository.save(requesterScore);
            log.info("✅ ReputationScore initialisé pour userId={}", event.requesterId());
        }

        // 3. Initialiser ReputationScore pour le provider s'il n'existe pas
        if (!reputationScoreRepository.existsById(event.providerId())) {
            ReputationScore providerScore = new ReputationScore();
            providerScore.setUserId(event.providerId());
            providerScore.setAverageRating(0.0);
            providerScore.setReviewCount(0);
            reputationScoreRepository.save(providerScore);
            log.info("✅ ReputationScore initialisé pour userId={}", event.providerId());
        }
    }
}
