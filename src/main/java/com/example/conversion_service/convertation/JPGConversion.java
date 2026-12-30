package com.example.conversion_service.convertation;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;
import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class JPGConversion implements AllConversion {

    @Override
    public boolean supportType(String extension) {
        return "jpg".equals(extension);
    }

    @Override
    public byte[] convert(InputStream stream) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try ( PDPageContentStream content =  new PDPageContentStream(document, page)){
                PDImageXObject image = JPEGFactory.createFromImage(document, ImageIO.read(stream));
                content.drawImage(image, 0, 0);
            }
            ByteArrayOutputStream saveForOut = new ByteArrayOutputStream();
            document.save(saveForOut);

            return saveForOut.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
