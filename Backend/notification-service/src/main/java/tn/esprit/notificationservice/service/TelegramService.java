package tn.esprit.notificationservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.notificationservice.entity.TelegramLink;
import tn.esprit.notificationservice.exception.BadRequestException;
import tn.esprit.notificationservice.exception.ResourceNotFoundException;
import tn.esprit.notificationservice.repository.TelegramLinkRepository;
import java.security.SecureRandom;

@Service
public class TelegramService {
    private final TelegramLinkRepository repository;
    private final SecureRandom random = new SecureRandom();
    public TelegramService(TelegramLinkRepository repository) { this.repository = repository; }

    @Transactional
    public TelegramLink generateLink(String userId) {
        if (repository.existsByUserId(userId)) throw new BadRequestException("Un compte Telegram est déjà associé ou un code est déjà en attente.");
        String code;
        do { code = String.format("%06d", random.nextInt(1_000_000)); } while (repository.existsByLinkCode(code));
        return repository.save(new TelegramLink(userId, code));
    }
    @Transactional
    public void unlink(String userId) {
        TelegramLink link = repository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Aucune association Telegram trouvée."));
        repository.delete(link);
    }
}
