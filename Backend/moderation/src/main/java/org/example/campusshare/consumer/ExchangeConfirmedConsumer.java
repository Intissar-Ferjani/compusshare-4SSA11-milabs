package org.example.campusshare.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campusshare.config.RabbitMQConfig;
import org.example.campusshare.entity.ConfirmedExchange;
import org.example.campusshare.entity.ReputationScore;
import org.example.campusshare.event.ExchangeConfirmedEvent;
import org.example.campusshare.repository.ConfirmedExchangeRepository;
import org.example.campusshare.repository.ReputationScoreRepository;
import org.example.campusshare.service.BadgeService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeConfirmedConsumer {

    private final ConfirmedExchangeRepository confirmedExchangeRepository;
    private final ReputationScoreRepository reputationScoreRepository;
    private final BadgeService badgeService;

    /**
     * Consomme les événements ExchangeConfirmed depuis RabbitMQ.
     * Lorsqu'un échange est confirmé :
     * 1. Enregistre l'échange confirmé de manière idempotente (permet d'ouvrir les avis croisés)
     * 2. Initialise le ReputationScore pour les nouveaux utilisateurs
     * 3. Vérifie et attribue les badges éligibles
     */
    @RabbitListener(queues = RabbitMQConfig.EXCHANGE_CONFIRMED_QUEUE)
    @Transactional
    public void handleExchangeConfirmed(ExchangeConfirmedEvent event) {
        if (event == null || event.exchangeId() == null
                || event.requesterId() == null || event.providerId() == null) {
            log.warn("Événement ExchangeConfirmed invalide ignoré : {}", event);
            return;
        }

        log.info("📥 [ASYNC] Réception ExchangeConfirmedEvent : exchangeId={}, requesterId={}, providerId={}",
                event.exchangeId(), event.requesterId(), event.providerId());

        // 1. Enregistrer l'échange confirmé si pas déjà fait (protection doublon)
        Optional<ConfirmedExchange> existing = confirmedExchangeRepository.findById(event.exchangeId());
        if (existing.isPresent()) {
            log.info("ℹ️ ConfirmedExchange déjà existant (doublon ignoré) : exchangeId={}", event.exchangeId());
            return;
        }

        ConfirmedExchange confirmedExchange = new ConfirmedExchange();
        confirmedExchange.setExchangeId(event.exchangeId());
        confirmedExchange.setExchangeUuid(event.exchangeUuid());
        confirmedExchange.setRequesterId(event.requesterId());
        confirmedExchange.setProviderId(event.providerId());
        confirmedExchange.setConfirmedAt(event.confirmedAt());
        confirmedExchange.setReviewOpened(true);
        confirmedExchangeRepository.save(confirmedExchange);
        log.info("✅ ConfirmedExchange enregistré : exchangeId={}", event.exchangeId());

        // 2. Initialiser ReputationScore et vérifier les badges pour requester et provider
        initializeScoreAndCheckBadges(event.requesterId());
        initializeScoreAndCheckBadges(event.providerId());
    }

    private void initializeScoreAndCheckBadges(Long userId) {
        if (!reputationScoreRepository.existsById(userId)) {
            ReputationScore score = new ReputationScore();
            score.setUserId(userId);
            score.setAverageRating(0.0);
            score.setReviewCount(0);
            reputationScoreRepository.save(score);
            log.info("✅ ReputationScore initialisé pour userId={}", userId);
        }
        badgeService.checkAndAwardBadges(userId);
    }
}
