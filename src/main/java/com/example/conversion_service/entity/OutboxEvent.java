package com.example.conversion_service.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "outbox")
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", length = 64)
    private String eventId;

    @Column(name = "payload", columnDefinition = "text")
    private String payload;

    @Column(name = "published")
    private boolean published;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public OutboxEvent(String eventId, String payload, boolean published, LocalDateTime createdAt) {
        this.eventId = eventId;
        this.payload = payload;
        this.published = published;
        this.createdAt = createdAt;
    }

    public OutboxEvent() {}
}