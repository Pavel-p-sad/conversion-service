package com.example.conversion_service.service;

import com.example.conversion_service.entity.InboxEvent;
import com.example.conversion_service.entity.OutboxEvent;
import com.example.conversion_service.repository.InboxRepository;
import com.example.conversion_service.repository.OutboxRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class InboxOutboxService {
    private final InboxRepository inboxRepository;
    private final OutboxRepository outboxRepository;

    public InboxOutboxService(InboxRepository inboxRepository, OutboxRepository outboxRepository) {
        this.inboxRepository = inboxRepository;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void addInboxAndOutbox(InboxEvent inboxEvent, OutboxEvent outboxEvent) {
        inboxRepository.save(inboxEvent);
        outboxRepository.save(outboxEvent);
    }
}
