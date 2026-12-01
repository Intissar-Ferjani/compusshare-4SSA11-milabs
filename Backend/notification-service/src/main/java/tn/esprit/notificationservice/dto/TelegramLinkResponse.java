package tn.esprit.notificationservice.dto;

import tn.esprit.notificationservice.entity.TelegramLink;
import java.time.LocalDateTime;

public record TelegramLinkResponse(String id, String userId, String linkCode, String chatId, LocalDateTime createdAt) {
    public static TelegramLinkResponse from(TelegramLink link) {
        return new TelegramLinkResponse(link.getId(), link.getUserId(), link.getLinkCode(), link.getChatId(), link.getCreatedAt());
    }
}
