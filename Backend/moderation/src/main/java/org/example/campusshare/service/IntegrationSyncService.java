package org.example.campusshare.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campusshare.client.ExchangeServiceClient;
import org.example.campusshare.client.NotificationServiceClient;
import org.example.campusshare.client.UserServiceClient;
import org.example.campusshare.client.dto.CreateNotificationDto;
import org.example.campusshare.client.dto.ExchangeSummaryDto;
import org.example.campusshare.client.dto.UserSummaryDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Centralise les appels synchrones OpenFeign vers user-service, notification-service et exchange,
 * avec gestion résiliente lorsque les autres microservices sont hors ligne ou sans jeton JWT.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IntegrationSyncService {

    private final UserServiceClient userServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final ExchangeServiceClient exchangeServiceClient;

    @Value("${campusshare.sync.strict-user-check:false}")
    private boolean strictUserCheck;

    @Value("${campusshare.sync.notify-via-feign:true}")
    private boolean notifyViaFeign;

    @Value("${campusshare.sync.suspend-user-via-feign:true}")
    private boolean suspendUserViaFeign;

    public void verifyUserActive(Long userId, String roleLabel) {
        if (userId == null) {
            return;
        }
        try {
            UserSummaryDto user = userServiceClient.getUserById(userId);
            if (user != null && !user.active()) {
                throw new IllegalStateException(
                        "L'utilisateur (" + roleLabel + ", id=" + userId + ") est suspendu ou inactif.");
            }
            log.debug("Vérification synchrone user-service réussie pour {} (id={})", roleLabel, userId);
        } catch (FeignException.NotFound ex) {
            if (strictUserCheck) {
                throw new NoSuchElementException("Utilisateur introuvable dans user-service : id=" + userId);
            }
            log.warn("Utilisateur id={} introuvable dans user-service (mode tolérant actif).", userId);
        } catch (FeignException ex) {
            if (strictUserCheck) {
                throw new IllegalStateException(
                        "Impossible de vérifier l'utilisateur id=" + userId + " auprès de user-service : " + ex.status());
            }
            log.warn("Vérification synchrone user-service ignorée pour id={} (statut/erreur : {}).",
                    userId, ex.getMessage());
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            if (strictUserCheck) {
                throw new IllegalStateException(
                        "Service user-service indisponible pour vérifier id=" + userId + " : " + ex.getMessage());
            }
            log.warn("Service user-service indisponible lors de la vérification de id={} : {}",
                    userId, ex.getMessage());
        }
    }

    public Optional<UserSummaryDto> fetchUser(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(userServiceClient.getUserById(userId));
        } catch (Exception ex) {
            log.warn("Impossible de récupérer l'utilisateur id={} via OpenFeign : {}", userId, ex.getMessage());
            return Optional.empty();
        }
    }

    public void suspendUser(Long userId) {
        if (!suspendUserViaFeign || userId == null) {
            return;
        }
        updateUserActiveStatus(userId, false);
    }

    public void reactivateUser(Long userId) {
        if (userId == null) {
            return;
        }
        updateUserActiveStatus(userId, true);
    }

    private void updateUserActiveStatus(Long userId, boolean active) {
        try {
            userServiceClient.setUserStatus(userId, active);
            log.info("Mise à jour synchrone du statut utilisateur (userId={}, active={}) via OpenFeign", userId, active);
        } catch (Exception ex) {
            log.warn("Mise à jour synchrone user-service non appliquée pour userId={} (active={}) : {}",
                    userId, active, ex.getMessage());
        }
    }

    public void sendNotification(Long userId, String type, String content) {
        if (!notifyViaFeign || userId == null) {
            return;
        }
        try {
            notificationServiceClient.createNotification(
                    new CreateNotificationDto(String.valueOf(userId), "PUSH", type, content));
            log.info("Notification synchrone envoyée à notification-service via OpenFeign (userId={}, type={})",
                    userId, type);
        } catch (Exception ex) {
            log.warn("Notification synchrone non envoyée à notification-service (userId={}, type={}) : {}",
                    userId, type, ex.getMessage());
        }
    }

    public List<ExchangeSummaryDto> fetchDoneExchanges() {
        try {
            List<ExchangeSummaryDto> exchanges = exchangeServiceClient.getExchanges("DONE");
            return exchanges != null ? exchanges : Collections.emptyList();
        } catch (Exception ex) {
            log.warn("Impossible de contacter exchange-service via OpenFeign : {}", ex.getMessage());
            return Collections.emptyList();
        }
    }
}
