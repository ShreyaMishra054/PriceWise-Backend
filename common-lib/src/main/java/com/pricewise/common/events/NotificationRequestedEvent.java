package com.pricewise.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequestedEvent {
    private String eventId;
    private Long userId;
    private String userEmail;
    private Long productId;
    private String title;
    private String message;
    private String channel;
    private Instant occurredAt;
}
