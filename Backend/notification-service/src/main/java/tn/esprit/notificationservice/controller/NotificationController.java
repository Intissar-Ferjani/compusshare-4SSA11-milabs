package tn.esprit.notificationservice.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.notificationservice.dto.CreateNotificationRequest;
import tn.esprit.notificationservice.dto.NotificationResponse;
import tn.esprit.notificationservice.enums.NotificationStatus;
import tn.esprit.notificationservice.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private static final String USER_HEADER = "X-User-Id";
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }

    /** Endpoint technique : création REST utilisée en remplacement de la consommation RabbitMQ. */
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public NotificationResponse create(@Valid @RequestBody CreateNotificationRequest request) { return NotificationResponse.from(service.create(request)); }

    @GetMapping("/me")
    public Page<NotificationResponse> mine(@RequestHeader(USER_HEADER) String userId,
            @RequestParam(required=false) NotificationStatus status,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        if (page < 0 || size < 1 || size > 100) throw new tn.esprit.notificationservice.exception.BadRequestException("page doit être >= 0 et size doit être compris entre 1 et 100.");
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return service.myNotifications(userId, status, pageable).map(NotificationResponse::from);
    }
    @GetMapping("/{id}")
    public NotificationResponse get(@PathVariable String id, @RequestHeader(USER_HEADER) String userId) { return NotificationResponse.from(service.getForUser(id, userId)); }
    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable String id, @RequestHeader(USER_HEADER) String userId) { return NotificationResponse.from(service.markRead(id, userId)); }
    @PatchMapping("/read-all")
    public MarkAllReadResponse markAllRead(@RequestHeader(USER_HEADER) String userId) { return new MarkAllReadResponse(service.markAllRead(userId)); }
    public record MarkAllReadResponse(int updatedCount) {}
}
