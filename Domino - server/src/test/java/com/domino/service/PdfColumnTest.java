package com.domino.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class PdfColumnTest {

    @Test
    public void testTwoColumnExtraction() throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4); // Width approx 595
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.setFont(PDType1Font.HELVETICA, 12);

                // 模拟双栏布局
                // 左栏 (x=50)
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Left Column Line 1");
                contentStream.newLineAtOffset(0, -20);
                contentStream.showText("Left Column Line 2");
                contentStream.endText();

                // 右栏 (x=350) - 注意：在PDF文件中，右栏的第一行可能比左栏的第二行y坐标更低或更高
                // 这里我们故意让右栏的内容在文件流中晚于左栏出现，但在y坐标上穿插
                contentStream.beginText();
                contentStream.newLineAtOffset(350, 700);
                contentStream.showText("Right Column Line 1");
                contentStream.newLineAtOffset(0, -20);
                contentStream.showText("Right Column Line 2");
                contentStream.endText();
            }

            // 测试提取
            ColumnAwareStripper stripper = new ColumnAwareStripper(Collections.emptyList(), page.getMediaBox());
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            
            String text = stripper.getText(document);
            System.out.println("提取的文本 (ColumnAware):\n" + text);

            // 验证顺序：左栏内容应该先于右栏内容出现
            // 如果是普通的一行到底提取，可能会出现:
            // Left Column Line 1
            // Right Column Line 1
            // Left Column Line 2
            // Right Column Line 2
            
            // 期望的分栏提取结果:
            // Left Column Line 1
            // Left Column Line 2
            // Right Column Line 1
            // Right Column Line 2
            
            int idxL1 = text.indexOf("Left Column Line 1");
            int idxL2 = text.indexOf("Left Column Line 2");
            int idxR1 = text.indexOf("Right Column Line 1");
            int idxR2 = text.indexOf("Right Column Line 2");

            assertTrue(idxL1 < idxR1, "左栏第一行应在右栏第一行之前");
            assertTrue(idxL2 < idxR1, "左栏第二行应在右栏第一行之前 (关键验证)");
        }
    }
}
