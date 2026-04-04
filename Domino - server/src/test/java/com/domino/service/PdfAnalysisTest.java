package com.domino.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import java.awt.geom.Rectangle2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PdfAnalysisTest {

    @Test
    public void testImageTextFiltering() throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            // 创建一个简单的1x1像素图像
            BufferedImage bufferedImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
            PDImageXObject pdImage = org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(document, bufferedImage);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // 1. 绘制图像 (位置: 100, 500, 宽: 200, 高: 100)
                // Y轴向上增长。图像区域: [100, 500] 到 [300, 600]
                contentStream.drawImage(pdImage, 100, 500, 200, 100);

                // 2. 绘制"图像内"文字 (Hidden Text)
                // 位置: 150, 550 (在图像区域内)
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.newLineAtOffset(150, 550);
                contentStream.showText("Hidden Text");
                contentStream.endText();

                // 3. 绘制"图像外"文字 (Visible Text)
                // 位置: 100, 400 (在图像下方)
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.newLineAtOffset(100, 400);
                contentStream.showText("Visible Text");
                contentStream.endText();
            }

            // --- 测试逻辑 ---

            // 1. 检测图像区域
            ImageRegionDetector detector = new ImageRegionDetector();
            detector.processPage(page);
            List<Rectangle2D> regions = detector.getImageRegions();

            assertEquals(1, regions.size(), "应检测到1个图像区域");
            Rectangle2D region = regions.get(0);
            
            // 验证区域坐标 (允许少量浮点误差)
            assertEquals(100, region.getX(), 0.1);
            assertEquals(500, region.getY(), 0.1);
            assertEquals(200, region.getWidth(), 0.1);
            assertEquals(100, region.getHeight(), 0.1);

            // 2. 提取文本 (使用 LayoutAwareStripper)
            LayoutAwareStripper stripper = new LayoutAwareStripper(regions);
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            
            String extractedText = stripper.getText(document);
            System.out.println("提取的文本:\n" + extractedText);

            // 验证结果
            assertTrue(extractedText.contains("Visible Text"), "应包含图像外文本");
            assertFalse(extractedText.contains("Hidden Text"), "不应包含图像内文本");
        }
    }
}
