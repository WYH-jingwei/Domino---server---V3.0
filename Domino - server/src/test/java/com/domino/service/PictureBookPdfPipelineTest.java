package com.domino.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PictureBookPdfPipelineTest {

    private static byte[] createPdfBytes() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
        document.add(new Paragraph("Hello Monkey"));
        document.newPage();
        document.add(new Paragraph("Jade Emperor"));
        document.close();
        return out.toByteArray();
    }

    @Test
    void shouldExtractPageTextsAndImages() throws Exception {
        byte[] pdf = createPdfBytes();
        MockMultipartFile file = new MockMultipartFile("file", "book.pdf", "application/pdf", pdf);

        FileProcessService service = new FileProcessService();
        List<String> pageTexts = service.parsePdfPagesText(file);
        assertTrue(pageTexts.size() >= 2);
        assertTrue(pageTexts.get(0).contains("Hello") || pageTexts.get(0).contains("Monkey"));
        assertTrue(pageTexts.get(1).contains("Jade") || pageTexts.get(1).contains("Emperor"));

        List<Map<String, Object>> images = service.extractPdfPageImages(file, 12);
        assertEquals(2, images.size());
        assertTrue(String.valueOf(images.get(0).get("dataUrl")).startsWith("data:image/png;base64,"));
        assertTrue((int) images.get(0).get("width") > 0);
        assertTrue((int) images.get(0).get("height") > 0);
    }
}

