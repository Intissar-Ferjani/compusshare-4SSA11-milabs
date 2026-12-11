package tn.esprit.exchangeservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.exchangeservice.dto.AvailabilityRequest;
import tn.esprit.exchangeservice.dto.AvailabilityResponse;
import tn.esprit.exchangeservice.service.AvailabilityService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/availabilities")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService service;

    @PostMapping
    public ResponseEntity<AvailabilityResponse> create(@Valid @RequestBody AvailabilityRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    /** GET /api/availabilities?userId=... */
    @GetMapping
    public List<AvailabilityResponse> findByUser(@RequestParam UUID userId) {
        return service.findByUser(userId);
    }

    /** GET /api/availabilities/check?userId=...&slot=2026-12-01T14:00:00 */
    @GetMapping("/check")
    public boolean isAvailable(@RequestParam UUID userId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime slot) {
        return service.isAvailable(userId, slot);
    }

    @GetMapping("/{id}")
    public AvailabilityResponse getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public AvailabilityResponse update(@PathVariable UUID id, @Valid @RequestBody AvailabilityRequest dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
