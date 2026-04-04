package com.domino.service;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class PhoneticLayoutService {

    @Value("${phonetic.layout.word.font-family:Doulos SIL}")
    private String wordPhoneticFont;

    @Value("${phonetic.layout.word.font-size:18}")
    private int wordPhoneticFontSize;

    @Value("${phonetic.layout.word.color:#666666}")
    private String wordPhoneticColor;

    @Value("${phonetic.layout.pdf.font-size:12}")
    private int pdfPhoneticFontSize;

    @Value("${phonetic.layout.pdf.color:#666666}")
    private String pdfPhoneticColor;

    private static final Pattern PAGE_NUMBER_PATTERN = Pattern.compile("^\\s*\\d+\\s*$");

    /**
     * 生成带音标的Word文档
     * 采用表格布局，实现单词与音标的上下对齐
     */
    public byte[] createPhoneticWord(String text, String phonetic) throws Exception {
        XWPFDocument document = new XWPFDocument();

        // 1. 数据清洗与对齐
        List<WordPhoneticPair> pairs = alignTextAndPhonetic(text, phonetic);

        // 2. 创建表格布局
        // 每行显示一定数量的单词（例如 5-8 个），避免表格过宽
        int columnsPerRow = 6; 
        
        XWPFTable table = document.createTable();
        // 移除边框 (Word表格默认有边框，设为无)
        table.getCTTbl().getTblPr().unsetTblBorders();

        XWPFTableRow phoneticRow = table.getRow(0); // 初始只有一行
        XWPFTableRow textRow = table.createRow();   // 创建第二行
        
        int currentColumn = 0;

        for (WordPhoneticPair pair : pairs) {
            // 如果是换行符或纯数字页码，跳过或处理（alignTextAndPhonetic已处理部分）
            // 这里简单处理：如果当前列满了，创建新表或新行？
            // POI表格列数扩展比较麻烦，通常预设列数。
            // 更好的方式：创建一个大表格，每两个Row是一组（音标行+单词行）。
            // 动态增加列直到 columnsPerRow，然后换行（即再加两个Row）。

            if (currentColumn >= columnsPerRow) {
                // 换行：添加新的音标行和单词行
                phoneticRow = table.createRow();
                textRow = table.createRow();
                currentColumn = 0;
            }

            // 获取或创建单元格
            XWPFTableCell phoneticCell = (phoneticRow.getTableCells().size() > currentColumn) 
                ? phoneticRow.getCell(currentColumn) 
                : phoneticRow.createCell();
                
            XWPFTableCell textCell = (textRow.getTableCells().size() > currentColumn) 
                ? textRow.getCell(currentColumn) 
                : textRow.createCell();

            // 填充内容
            setCellText(phoneticCell, pair.phonetic, true);
            setCellText(textCell, pair.word, false);

            currentColumn++;
        }
        
        // 补齐剩余的空单元格（如果有），保持表格结构完整
        while (currentColumn < columnsPerRow) {
             if (phoneticRow.getTableCells().size() <= currentColumn) phoneticRow.createCell();
             if (textRow.getTableCells().size() <= currentColumn) textRow.createCell();
             currentColumn++;
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        document.write(outputStream);
        document.close();
        
        return outputStream.toByteArray();
    }

    /**
     * 生成带音标的PDF文档
     * 使用PdfPTable实现严格对齐
     */
    public byte[] createPhoneticPdf(String text, String phonetic) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Document document = new Document(com.itextpdf.text.PageSize.A4, 30, 30, 30, 30);
        PdfWriter writer = PdfWriter.getInstance(document, outputStream);

        document.open();

        BaseFont phoneticFont;
        BaseFont textFont;
        
        try {
            // 尝试加载支持音标的字体
            // 注意：实际生产环境应确保字体文件存在于 classpath 或系统中
            phoneticFont = BaseFont.createFont("times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            textFont = BaseFont.createFont("times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        } catch (Exception e) {
            // 降级字体，可能不支持部分音标符号
            phoneticFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            textFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        }

        List<WordPhoneticPair> pairs = alignTextAndPhonetic(text, phonetic);

        // 创建表格，6列
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.getDefaultCell().setBorder(0); // 无边框
        table.getDefaultCell().setPadding(5);
        table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_CENTER);

        for (WordPhoneticPair pair : pairs) {
            PdfPCell cell = new PdfPCell();
            cell.setBorder(0);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPaddingBottom(10); // 单元格间距

            // 音标段落
            Paragraph pPhonetic = new Paragraph(pair.phonetic, new Font(phoneticFont, 10, Font.ITALIC, BaseColor.GRAY));
            pPhonetic.setAlignment(Element.ALIGN_CENTER);
            cell.addElement(pPhonetic);

            // 单词段落
            Paragraph pWord = new Paragraph(pair.word, new Font(textFont, 12, Font.NORMAL, BaseColor.BLACK));
            pWord.setAlignment(Element.ALIGN_CENTER);
            cell.addElement(pWord);

            table.addCell(cell);
        }

        // 补齐空单元格
        table.completeRow();
        
        document.add(table);
        document.close();
        writer.close();

        return outputStream.toByteArray();
    }

    // --- 辅助方法 ---

    private void setCellText(XWPFTableCell cell, String text, boolean isPhonetic) {
        // 清除原有段落
        cell.removeParagraph(0);
        XWPFParagraph p = cell.addParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = p.createRun();
        run.setText(text);
        if (isPhonetic) {
            run.setFontSize(10);
            run.setColor("666666");
            run.setItalic(true);
            run.setFontFamily("Doulos SIL");
        } else {
            run.setFontSize(12);
            run.setColor("000000");
        }
    }

    private List<WordPhoneticPair> alignTextAndPhonetic(String text, String phonetic) {
        List<WordPhoneticPair> pairs = new ArrayList<>();
        
        // 简单清洗：移除可能的页码行 (如单独的 "1", " 2 " 等)
        // 注意：这可能会误伤正文中的数字，需谨慎。但针对绘本，正文通常是句子。
        // 这里我们按空白字符分割单词，然后在遍历时过滤纯数字单词（如果认为是页码）
        
        String[] words = text.split("\\s+");
        // 音标字符串通常已经是清洗过的或由API生成的，假设与单词一一对应（理想情况）
        // 如果音标数量与单词不一致，尽量对齐
        String[] phonetics = phonetic.split("\\s+");

        int minLen = Math.min(words.length, phonetics.length);
        
        for (int i = 0; i < minLen; i++) {
            String w = words[i];
            String p = phonetics[i];
            
            // 过滤规则：如果单词是纯数字且看起来像页码（比如长度<3），则跳过
            // 并在音标中也跳过对应的（假设音标生成器也生成了该数字的音标）
            if (isPageNumber(w)) {
                continue;
            }
            
            // 如果音标是占位符 "-"，则在显示时替换为空字符串，保持对齐但不可见
            if ("-".equals(p)) {
                p = "";
            }
            
            pairs.add(new WordPhoneticPair(w, p));
        }
        
        return pairs;
    }
    
    private boolean isPageNumber(String s) {
        return PAGE_NUMBER_PATTERN.matcher(s).matches();
    }

    private static class WordPhoneticPair {
        String word;
        String phonetic;

        public WordPhoneticPair(String word, String phonetic) {
            this.word = word;
            this.phonetic = phonetic;
        }
    }
}
