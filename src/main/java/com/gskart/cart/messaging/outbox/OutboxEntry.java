package com.gskart.cart.messaging.outbox;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEntry {
    private String id;
    private String destination;
    private String key;
    private String eventType;
    private String payloadType;
    private String payload;
    private long createdAt;
    private int attempts;
}
