package com.example.conversion_service.service;
import com.example.conversion_service.convertation.AllConversion;
import com.example.conversion_service.entity.InboxEvent;
import com.example.conversion_service.entity.OutboxEvent;
import com.example.conversion_service.event.PDFFilePathEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.stereotype.Service;
import com.example.conversion_service.event.FilePathEvent;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FileConversionService {
    private final MinioClient minioClient;
    private final List<AllConversion> allConversions;
    private final ObjectMapper objectMapper;
    private final InboxOutboxService inboxOutboxService;

    public FileConversionService(MinioClient minioClient,
                                 List<AllConversion> allConversions,
                                 ObjectMapper objectMapper,
                                 InboxOutboxService inboxOutboxService) {
        this.minioClient = minioClient;
        this.allConversions = allConversions;
        this.objectMapper = objectMapper;
        this.inboxOutboxService = inboxOutboxService;
    }

    public String fileExtensionCheck (FilePathEvent filePathEvent){
        String extensionCheck = Paths.get(filePathEvent.path())
                .getFileName()
                .toString();
        int index = extensionCheck.lastIndexOf(".");
        if(index == -1){
            throw new IllegalArgumentException("неверное имя файла");
        }
        return extensionCheck.substring(index+1);
    }

    public InputStream downloadFile (FilePathEvent filePathEvent) throws Exception{
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket("files")
                        .object(filePathEvent.path())
                        .build());
    }

    public void uploadFile(byte[] pdfBytes, String key) throws Exception{
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket("files")
                        .object(key)
                        .stream(new ByteArrayInputStream(pdfBytes), pdfBytes.length, -1)
                        .contentType("application/pdf")
                        .build());
    }

    public void buildOutboxEvent(FilePathEvent filePathEvent) {
        try {
            InboxEvent inboxEvent = new InboxEvent(filePathEvent.eventId(), LocalDateTime.now());
            OutboxEvent outboxEvent = new OutboxEvent(
                    filePathEvent.eventId(),
                    objectMapper.writeValueAsString(new PDFFilePathEvent(null, filePathEvent.eventId(), "FAILED")),
                    false,
                    LocalDateTime.now());
            inboxOutboxService.addInboxAndOutbox(inboxEvent, outboxEvent);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось записать outbox-событие об ошибке", e);
        }
    }

    public void terminateFileConvertion(FilePathEvent filePathEvent) {
        try {
            String extensionFile = fileExtensionCheck(filePathEvent);
            AllConversion firstWellConvert = allConversions.stream()
                    .filter(oneAsConvert -> oneAsConvert.supportType(extensionFile))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Файл не поддерживается"));
            try (InputStream stream = downloadFile(filePathEvent)) {
                byte[] pdfBytes = firstWellConvert.convert(stream);

                String path = filePathEvent.path();
                String withoutExt = path.substring(0, path.lastIndexOf("."));
                String pdfKey = "itog/" + withoutExt + ".pdf";

                uploadFile(pdfBytes, pdfKey);

                InboxEvent inboxEvent = new InboxEvent(filePathEvent.eventId(), LocalDateTime.now());
                OutboxEvent outboxEvent = new OutboxEvent(
                        filePathEvent.eventId(),
                        objectMapper.writeValueAsString(
                                new PDFFilePathEvent(pdfKey, filePathEvent.eventId(), "SUCCESS")),
                        false,
                        LocalDateTime.now());
                inboxOutboxService.addInboxAndOutbox(inboxEvent, outboxEvent);
            }
        } catch (Exception e) {
            buildOutboxEvent(filePathEvent);
            throw new RuntimeException(e);
        }
    }
}