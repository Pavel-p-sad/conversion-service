package com.example.conversion_service.convertation;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class TXTConversion implements AllConversion {

    @Override
    public boolean supportType(String extension) {
        return "txt".equals(extension);
    }

    @Override
    public byte[] convert(InputStream stream) {
        try (PDDocument document = new PDDocument()){
            PDPage page = new PDPage();
                document.addPage(page);
                String text = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                    PDPageContentStream contentStream = new PDPageContentStream(document, page);
                        contentStream.beginText();
                        contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                        contentStream.newLineAtOffset(50, 700);
                        contentStream.showText(text);
                        contentStream.endText();
                    ByteArrayOutputStream saveForOut = new ByteArrayOutputStream();
                document.save(saveForOut);
            return saveForOut.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
