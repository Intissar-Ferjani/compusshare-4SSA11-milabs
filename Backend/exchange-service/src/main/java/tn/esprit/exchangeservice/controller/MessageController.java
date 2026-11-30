package tn.esprit.exchangeservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.exchangeservice.dto.MessageRequest;
import tn.esprit.exchangeservice.dto.MessageResponse;
import tn.esprit.exchangeservice.service.MessageService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/exchanges/{exchangeId}/messages")
@RequiredArgsConstructor
public class MessageController {

    private static final String USER_HEADER = "X-User-Id";

    private final MessageService service;

    @GetMapping
    public List<MessageResponse> list(@PathVariable UUID exchangeId,
                                      @RequestHeader(USER_HEADER) UUID userId) {
        return service.list(exchangeId, userId);
    }

    @PostMapping
    public ResponseEntity<MessageResponse> send(@PathVariable UUID exchangeId,
                                                @RequestHeader(USER_HEADER) UUID userId,
                                                @Valid @RequestBody MessageRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.send(exchangeId, userId, dto));
    }

    @PutMapping("/{messageId}")
    public MessageResponse update(@PathVariable UUID exchangeId,
                                  @PathVariable UUID messageId,
                                  @RequestHeader(USER_HEADER) UUID userId,
                                  @Valid @RequestBody MessageRequest dto) {
        return service.update(exchangeId, messageId, userId, dto);
    }

    @DeleteMapping("/{messageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID exchangeId,
                       @PathVariable UUID messageId,
                       @RequestHeader(USER_HEADER) UUID userId) {
        service.delete(exchangeId, messageId, userId);
    }
}
