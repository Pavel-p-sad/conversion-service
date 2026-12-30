package com.example.conversion_service.kafka;

import com.example.conversion_service.event.FilePathEvent;
import com.example.conversion_service.repository.InboxRepository;
import com.example.conversion_service.service.FileConversionService;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class FileEventConsumer {
    private final FileConversionService fileConversionService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final MinioClient minioClient;
    private final InboxRepository inboxRepository;

    public FileEventConsumer(FileConversionService fileConversionService,
                             KafkaTemplate<String, Object> kafkaTemplate,
                             MinioClient minioClient,
                             InboxRepository inboxRepository) {
        this.fileConversionService = fileConversionService;
        this.kafkaTemplate = kafkaTemplate;
        this.minioClient = minioClient;
        this.inboxRepository = inboxRepository;
    }

    @KafkaListener(topics = "inputFilePath", groupId = "A")
    public void consumer(FilePathEvent filePathEvent) {
        if (inboxRepository.existsById(filePathEvent.eventId())) {
            return;
        }
        try {
            minioClient.statObject(StatObjectArgs.builder()
                    .bucket("files")
                    .object(filePathEvent.path())
                    .build());
            fileConversionService.terminateFileConvertion(filePathEvent);
        } catch (ErrorResponseException e) {
            if (e.response().code() == 404) {
                kafkaTemplate.send("brokenEvent", filePathEvent);
            } else {
                throw new RuntimeException(e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}