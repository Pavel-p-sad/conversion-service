package com.example.conversion_service.scheduled;

import com.example.conversion_service.entity.OutboxEvent;
import com.example.conversion_service.event.PDFFilePathEvent;
import com.example.conversion_service.repository.OutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
public class OutboxGo {
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxGo(OutboxRepository outboxRepository,
                    KafkaTemplate<String, Object> kafkaTemplate,
                    ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishConvertedEvent(PDFFilePathEvent payload) {
        try {
            kafkaTemplate.send("pdfFile", payload).get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void outboxGo() throws JsonProcessingException {
        List<OutboxEvent> pending = outboxRepository.findByPublishedFalseOrderByIdAsc(PageRequest.of(0, 50));
        for (OutboxEvent event : pending) {
            PDFFilePathEvent payload = objectMapper.readValue(event.getPayload(), PDFFilePathEvent.class);
            publishConvertedEvent(payload);
            event.setPublished(true);
        }
        outboxRepository.saveAll(pending);
    }
}
