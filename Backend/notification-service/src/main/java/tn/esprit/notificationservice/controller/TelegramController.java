package tn.esprit.notificationservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.notificationservice.dto.TelegramLinkResponse;
import tn.esprit.notificationservice.service.TelegramService;
import tn.esprit.notificationservice.repository.TelegramLinkRepository;
import java.util.Map;

@RestController
@RequestMapping("/api/telegram/link")
public class TelegramController {
    private static final String USER_HEADER = "X-User-Id";
    private final TelegramService service;
    private final TelegramLinkRepository repository;
    public TelegramController(TelegramService service, TelegramLinkRepository repository) { this.service=service; this.repository=repository; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public TelegramLinkResponse generate(@RequestHeader(USER_HEADER) String userId) { return TelegramLinkResponse.from(service.generateLink(userId)); }
    @DeleteMapping @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlink(@RequestHeader(USER_HEADER) String userId) { service.unlink(userId); }
    @GetMapping
    public Map<String,Object> status(@RequestHeader(USER_HEADER) String userId) {
        return repository.findByUserId(userId).<Map<String,Object>>map(link -> Map.of("linked", link.getChatId()!=null, "linkCode", link.getLinkCode(), "createdAt", link.getCreatedAt()))
                .orElseGet(() -> Map.of("linked", false));
    }
}
