package com.gskart.cart.messaging.outbox;

import com.gskart.commons.messaging.DomainEvent;

import java.util.List;

public interface OutboxStore {
    void append(DomainEvent event);

    List<OutboxEntry> claimDue(int batchSize);

    void markPublished(OutboxEntry entry);

    void reschedule(OutboxEntry entry, long delayMillis);

    void deadLetter(OutboxEntry entry);

    DomainEvent toDomainEvent(OutboxEntry entry);
}
