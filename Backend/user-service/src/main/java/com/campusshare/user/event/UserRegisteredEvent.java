package com.campusshare.user.event;

import java.time.LocalDateTime;

public class UserRegisteredEvent {

    private final Long userId;
    private final String email;
    private final LocalDateTime occurredAt;

    public UserRegisteredEvent(Long userId, String email) {
        this.userId = userId;
        this.email = email;
        this.occurredAt = LocalDateTime.now();
    }

    public Long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
