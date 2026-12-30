package com.example.conversion_service.convertation;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

@Component
public class ZIPConversion implements AllConversion{

    private final List<AllConversion> allConversions;

    public ZIPConversion(List<AllConversion> allConversions) {
        this.allConversions = allConversions;
    }

    @Override
    public boolean supportType(String extension) {
        return "zip".equals(extension);
    }

    @Override
    public byte[] convert(InputStream inputStream) {
        try (ZipInputStream zipInputStream = new ZipInputStream(inputStream)){
            ZipEntry entry;
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zipOutputStream = new ZipOutputStream(byteArrayOutputStream);
                while((entry = zipInputStream.getNextEntry()) != null) {
                    String zipName = entry.getName();
                    String extension = zipName.substring(zipName.lastIndexOf('.') + 1);
                    byte[] fileBytes = zipInputStream.readAllBytes();
                    String nameOffExtension = zipName.substring(0, zipName.lastIndexOf("."));

                    AllConversion firstWellConvert = allConversions.stream()
                            .filter(oneAsConvert -> oneAsConvert.supportType(extension))
                            .findFirst()
                            .orElseThrow(() -> new RuntimeException("Файл не поддерживается"));

                    byte[] finishConvertOneFileAsZip = firstWellConvert.convert(new ByteArrayInputStream(fileBytes));
                    ZipEntry zipEntry = new ZipEntry(nameOffExtension + ".pdf");
                    zipOutputStream.putNextEntry(zipEntry);
                    zipOutputStream.write(finishConvertOneFileAsZip);
                    zipOutputStream.closeEntry();
                }
                zipOutputStream.close();
            return byteArrayOutputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}