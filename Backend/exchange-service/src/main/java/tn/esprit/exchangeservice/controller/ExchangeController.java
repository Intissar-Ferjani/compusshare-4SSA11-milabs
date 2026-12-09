package tn.esprit.exchangeservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.exchangeservice.dto.ExchangeCreateRequest;
import tn.esprit.exchangeservice.dto.ExchangeResponse;
import tn.esprit.exchangeservice.dto.ExchangeUpdateRequest;
import tn.esprit.exchangeservice.entity.ExchangeStatus;
import tn.esprit.exchangeservice.service.ExchangeService;

import java.util.List;
import java.util.UUID;

/**
 * The caller is identified by the X-User-Id header.
 * Later, the API Gateway will fill it from the JWT.
 */
@RestController
@RequestMapping("/api/exchanges")
@RequiredArgsConstructor
public class ExchangeController {

    private static final String USER_HEADER = "X-User-Id";

    private final ExchangeService service;

    @PostMapping
    public ResponseEntity<ExchangeResponse> create(@RequestHeader(USER_HEADER) UUID userId,
                                                   @Valid @RequestBody ExchangeCreateRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto, userId));
    }

    /** Admin / debug: all exchanges, optional ?status=PENDING. */
    @GetMapping
    public List<ExchangeResponse> findAll(@RequestParam(required = false) ExchangeStatus status) {
        return service.findAll(status);
    }

    @GetMapping("/me")
    public List<ExchangeResponse> findMine(@RequestHeader(USER_HEADER) UUID userId) {
        return service.findMine(userId);
    }

    @GetMapping("/{id}")
    public ExchangeResponse getById(@PathVariable UUID id, @RequestHeader(USER_HEADER) UUID userId) {
        return service.getById(id, userId);
    }

    @PutMapping("/{id}")
    public ExchangeResponse update(@PathVariable UUID id,
                                   @RequestHeader(USER_HEADER) UUID userId,
                                   @Valid @RequestBody ExchangeUpdateRequest dto) {
        return service.update(id, userId, dto);
    }

    @PatchMapping("/{id}/accept")
    public ExchangeResponse accept(@PathVariable UUID id, @RequestHeader(USER_HEADER) UUID userId) {
        return service.accept(id, userId);
    }

    @PatchMapping("/{id}/confirm")
    public ExchangeResponse confirm(@PathVariable UUID id, @RequestHeader(USER_HEADER) UUID userId) {
        return service.confirm(id, userId);
    }

    @PatchMapping("/{id}/cancel")
    public ExchangeResponse cancel(@PathVariable UUID id, @RequestHeader(USER_HEADER) UUID userId) {
        return service.cancel(id, userId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @RequestHeader(USER_HEADER) UUID userId) {
        service.delete(id, userId);
    }
}
