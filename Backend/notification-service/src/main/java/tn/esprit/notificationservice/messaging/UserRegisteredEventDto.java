package tn.esprit.notificationservice.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserRegisteredEventDto {

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("userId")
    private Long userId;

    @JsonProperty("email")
    private String email;

    @JsonProperty("occurredAt")
    private String occurredAt;

    // Constructors
    public UserRegisteredEventDto() {}

    public UserRegisteredEventDto(String eventType, Long userId, String email, String occurredAt) {
        this.eventType = eventType;
        this.userId = userId;
        this.email = email;
        this.occurredAt = occurredAt;
    }

    // Getters
    public String getEventType() { return eventType; }
    public Long getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getOccurredAt() { return occurredAt; }

    // Setters
    public void setEventType(String eventType) { this.eventType = eventType; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setEmail(String email) { this.email = email; }
    public void setOccurredAt(String occurredAt) { this.occurredAt = occurredAt; }
}
