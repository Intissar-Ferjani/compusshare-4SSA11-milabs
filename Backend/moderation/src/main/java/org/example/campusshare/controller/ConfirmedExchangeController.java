package org.example.campusshare.controller;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.client.dto.ExchangeSummaryDto;
import org.example.campusshare.entity.ConfirmedExchange;
import org.example.campusshare.repository.ConfirmedExchangeRepository;
import org.example.campusshare.service.IntegrationSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/confirmed-exchanges")
@RequiredArgsConstructor
public class ConfirmedExchangeController {

    private final ConfirmedExchangeRepository confirmedExchangeRepository;
    private final IntegrationSyncService integrationSyncService;

    /**
     * Liste les échanges confirmés reçus de manière asynchrone via RabbitMQ (ExchangeConfirmed).
     */
    @GetMapping
    public ResponseEntity<List<ConfirmedExchange>> getConfirmedExchanges() {
        return ResponseEntity.ok(confirmedExchangeRepository.findAll());
    }

    /**
     * Interroge en synchrone (OpenFeign) les échanges au statut DONE auprès de exchange-service.
     */
    @GetMapping("/remote-done")
    public ResponseEntity<List<ExchangeSummaryDto>> getRemoteDoneExchanges() {
        return ResponseEntity.ok(integrationSyncService.fetchDoneExchanges());
    }
}
