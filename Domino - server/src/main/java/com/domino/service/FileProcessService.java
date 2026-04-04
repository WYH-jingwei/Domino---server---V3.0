package com.domino.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDPage;
import java.awt.geom.Rectangle2D;

/**
 * 文件处理服务类
 * 处理文件上传、解析和导出相关的业务逻辑
 */
@Service
public class FileProcessService {

    private static final Logger logger = LoggerFactory.getLogger(FileProcessService.class);

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB
    private static final String[] ALLOWED_EXTENSIONS = {"txt", "csv", "doc", "docx", "xls", "xlsx", "pdf"};

    @Value("${animation.service.url:http://localhost:8000}")
    private String animationServiceUrl;

    @Value("${animation.service.timeout:60000}")
    private int animationServiceTimeout;
    
    /**
     * 验证上传文件
     * @param file 上传的文件
     * @return 验证结果
     * @throws IllegalArgumentException 文件验证失败时抛出异常
     */
    public void validateFile(MultipartFile file) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过50MB");
        }
        
        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名无效");
        }
        
        String extension = getFileExtension(originalFilename).toLowerCase();
        boolean allowed = false;
        for (String ext : ALLOWED_EXTENSIONS) {
            if (ext.equals(extension)) {
                allowed = true;
                break;
            }
        }
        
        if (!allowed) {
            throw new IllegalArgumentException("只支持TXT、CSV、Word、Excel和PDF文件格式");
        }
    }
    
    /**
     * 解析上传的文件，提取单词列表
     * @param file 上传的文件
     * @return 单词列表
     * @throws IOException 文件读取异常
     */
    public List<String> parseFile(MultipartFile file) throws IOException {
        // 验证文件
        validateFile(file);
        
        List<String> words = new ArrayList<>();
        String extension = getFileExtension(file.getOriginalFilename()).toLowerCase();
        
        logger.info("开始解析文件 - 扩展名: {}, 文件名: {}", extension, file.getOriginalFilename());
        
        if ("txt".equals(extension)) {
            words = parseTxtFile(file);
        } else if ("csv".equals(extension)) {
            words = parseCsvFile(file);
        } else if ("doc".equals(extension) || "docx".equals(extension)) {
            words = parseWordFile(file);
        } else if ("xls".equals(extension) || "xlsx".equals(extension)) {
            words = parseExcelFile(file);
        }
        
        // 去重
        List<String> uniqueWords = new ArrayList<>(new java.util.HashSet<>(words));
        logger.info("文件解析完成 - 原始单词数: {}, 去重后: {}", words.size(), uniqueWords.size());
        
        // 限制单词数量
        if (uniqueWords.size() > 1000) {
            throw new IllegalArgumentException("单次查询单词数量不能超过1000个");
        }
        
        return uniqueWords;
    }
    
    /**
     * 解析TXT文件
     * @param file TXT文件
     * @return 单词列表
     * @throws IOException 文件读取异常
     */
    private List<String> parseTxtFile(MultipartFile file) throws IOException {
        List<String> words = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 清洗每行文本，提取单词
                String[] lineWords = cleanAndSplitText(line);
                for (String word : lineWords) {
                    if (!word.isEmpty()) {
                        words.add(word);
                    }
                }
            }
        }
        
        return words;
    }
    
    /**
     * 解析CSV文件
     * @param file CSV文件
     * @return 单词列表
     * @throws IOException 文件读取异常
     */
    private List<String> parseCsvFile(MultipartFile file) throws IOException {
        List<String> words = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 简单的CSV解析，按逗号分割
                String[] parts = line.split(",");
                for (String part : parts) {
                    part = part.trim();
                    if (!part.isEmpty()) {
                        // 清洗每个字段，提取单词
                        String[] partWords = cleanAndSplitText(part);
                        for (String word : partWords) {
                            if (!word.isEmpty()) {
                                words.add(word);
                            }
                        }
                    }
                }
            }
        }
        
        return words;
    }
    
    /**
     * 清洗文本并分割成单词
     * @param text 原始文本
     * @return 单词数组
     */
    private String[] cleanAndSplitText(String text) {
        // 移除非字母字符，保留单词
        String cleaned = text.replaceAll("[^a-zA-Z]", " ");
        // 分割并去重
        return Pattern.compile("\\s+")
                .splitAsStream(cleaned)
                .filter(word -> word.length() > 0)
                .toArray(String[]::new);
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex >= 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
    }
    
    /**
     * 解析Word文件
     * @param file Word文件
     * @return 单词列表
     * @throws IOException 文件读取异常
     */
    private List<String> parseWordFile(MultipartFile file) throws IOException {
        List<String> words = new ArrayList<>();
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text != null && !text.trim().isEmpty()) {
                    String[] fileWords = cleanAndSplitText(text);
                    for (String word : fileWords) {
                        if (!word.isEmpty()) {
                            words.add(word);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new IOException("解析Word文件失败: " + e.getMessage(), e);
        }
        return words;
    }
    
    /**
     * 解析Excel文件
     * @param file Excel文件
     * @return 单词列表
     * @throws IOException 文件读取异常
     */
    private List<String> parseExcelFile(MultipartFile file) throws IOException {
        List<String> words = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            // 遍历所有工作表
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                // 遍历所有行
                for (Row row : sheet) {
                    // 遍历所有单元格
                    for (Cell cell : row) {
                        String cellValue = getCellValueAsString(cell);
                        if (!cellValue.isEmpty()) {
                            // 清洗单元格内容并提取单词
                            String[] cellWords = cleanAndSplitText(cellValue);
                            for (String word : cellWords) {
                                if (!word.isEmpty()) {
                                    words.add(word);
                                }
                            }
                        }
                    }
                }
            }
        }
        return words;
    }
    
    /**
     * 获取Excel单元格内容作为字符串
     * @param cell 单元格
     * @return 单元格内容字符串
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // 如果是日期格式，转换为字符串
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return "";
        }
    }
    
    /**
     * 导出结果为Excel文件
     * @param data 数据列表，每行数据为一个String数组
     * @param outputStream 输出流
     * @throws IOException IO异常
     */
    public void exportToExcel(List<String[]> data, OutputStream outputStream) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("音标查询结果");
        
        // 创建表头行
        if (!data.isEmpty()) {
            String[] headers = {"单词", "英式音标", "美式音标", "音频URL", "置信度"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据行
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i + 1);
                String[] rowData = data.get(i);
                for (int j = 0; j < rowData.length; j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(rowData[j]);
                }
            }
        }
        
        // 自动调整列宽
        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }
        
        workbook.write(outputStream);
        workbook.close();
    }

    /**
     * RFC 4180 风格 CSV，UTF-8 带 BOM，便于 Excel 打开
     */
    public byte[] buildUtf8BomCsv(List<String[]> rows) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bos.write(0xEF);
        bos.write(0xBB);
        bos.write(0xBF);
        try (OutputStreamWriter w = new OutputStreamWriter(bos, StandardCharsets.UTF_8)) {
            for (String[] row : rows) {
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) {
                        w.write(',');
                    }
                    w.write(escapeCsvField(row[i] == null ? "" : row[i]));
                }
                w.write('\n');
            }
            w.flush();
        }
        return bos.toByteArray();
    }

    private static String escapeCsvField(String s) {
        boolean needQuote = s.indexOf(',') >= 0 || s.indexOf('"') >= 0 || s.indexOf('\n') >= 0 || s.indexOf('\r') >= 0;
        String t = s.replace("\"", "\"\"");
        if (needQuote) {
            return "\"" + t + "\"";
        }
        return t;
    }
    
    /**
     * 导出结果为PDF文件
     * @param data 数据列表，每行数据为一个String数组
     * @param outputStream 输出流
     * @throws IOException IO异常
     * @throws DocumentException PDF生成异常
     */
    public void exportToPdf(List<String[]> data, OutputStream outputStream) throws IOException, DocumentException {
        Document document = new Document();
        PdfWriter.getInstance(document, outputStream);
        document.open();
        
        // 添加标题
        document.add(new Paragraph("Domino英语音标查询结果\n"));
        
        // 添加数据
        for (String[] rowData : data) {
            StringBuilder rowBuilder = new StringBuilder();
            rowBuilder.append("单词: ").append(rowData[0]).append("\n");
            if (rowData.length > 1) rowBuilder.append("英式音标: ").append(rowData[1]).append("\n");
            if (rowData.length > 2) rowBuilder.append("美式音标: ").append(rowData[2]).append("\n");
            if (rowData.length > 4) rowBuilder.append("置信度: ").append(rowData[4]).append("\n");
            rowBuilder.append("------------------------\n");
            
            document.add(new Paragraph(rowBuilder.toString()));
        }
        
        document.close();
    }

    /**
     * 解析文档文件（Word或PDF）提取文本内容
     * @param file 文档文件
     * @param extension 文件扩展名
     * @return 文本内容
     * @throws IOException 文件读取异常
     */
    public String parseDocument(MultipartFile file, String extension) throws IOException {
        if ("docx".equals(extension)) {
            return parseDocxFile(file);
        } else if ("pdf".equals(extension)) {
            return parsePdfFile(file);
        }
        throw new IllegalArgumentException("不支持的文件格式: " + extension);
    }

    /**
     * 解析DOCX文件提取文本
     * @param file DOCX文件
     * @return 文本内容
     * @throws IOException 文件读取异常
     */
    private String parseDocxFile(MultipartFile file) throws IOException {
        StringBuilder content = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(file.getInputStream())) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text != null && !text.trim().isEmpty()) {
                    content.append(text).append("\n");
                }
            }
        }
        return content.toString();
    }

    /**
     * 解析PDF文件提取文本（增强版：过滤图像区域内的干扰文本）
     * @param file PDF文件
     * @return 文本内容
     * @throws IOException 文件读取异常
     */
    private String parsePdfFile(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            StringBuilder fullText = new StringBuilder();
            
            // 遍历每一页进行处理
            for (int i = 0; i < document.getNumberOfPages(); i++) {
                PDPage page = document.getPage(i);
                
                // 1. 检测当前页面的图像区域
                ImageRegionDetector imageDetector = new ImageRegionDetector();
                imageDetector.processPage(page);
                List<Rectangle2D> imageRegions = imageDetector.getImageRegions();
                
                // 2. 提取文本（使用智能分栏提取器）
                // ColumnAwareStripper 会自动处理 过滤图像文本 + 双栏重排
                ColumnAwareStripper stripper = new ColumnAwareStripper(imageRegions, page.getMediaBox());
                stripper.setStartPage(i + 1);
                stripper.setEndPage(i + 1);
                
                // 3. 拼接文本
                String pageText = stripper.getText(document);
                fullText.append(pageText);
            }
            
            return fullText.toString();
        }
    }

    public List<String> parsePdfPagesText(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            List<String> pages = new ArrayList<>();

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                PDPage page = document.getPage(i);

                ImageRegionDetector imageDetector = new ImageRegionDetector();
                imageDetector.processPage(page);
                List<Rectangle2D> imageRegions = imageDetector.getImageRegions();

                ColumnAwareStripper stripper = new ColumnAwareStripper(imageRegions, page.getMediaBox());
                stripper.setStartPage(i + 1);
                stripper.setEndPage(i + 1);
                String pageText = stripper.getText(document);
                pages.add(pageText == null ? "" : pageText.trim());
            }

            return pages;
        }
    }

    public List<Map<String, Object>> extractPdfPageImages(MultipartFile file, int maxPages) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            int pageCount = document.getNumberOfPages();
            int pagesToRender = Math.min(pageCount, Math.max(1, maxPages));

            PDFRenderer renderer = new PDFRenderer(document);
            List<Map<String, Object>> images = new ArrayList<>();

            for (int i = 0; i < pagesToRender; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, 120);
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                ImageIO.write(image, "png", outputStream);

                String base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray());
                images.add(Map.of(
                    "index", i,
                    "width", image.getWidth(),
                    "height", image.getHeight(),
                    "dataUrl", "data:image/png;base64," + base64
                ));
            }

            return images;
        }
    }

    /**
     * 导出动画为视频（调用Python微服务）
     * @param animationData 动画数据
     * @param format 视频格式（mp4, gif, webm）
     * @param quality 视频质量（high, medium, low）
     * @return 视频文件字节数组
     * @throws IOException 文件处理异常
     */
    public byte[] exportAnimationVideo(String animationData, String format, String quality) throws IOException {
        RestTemplate restTemplate = new RestTemplate();

        Map<String, String> request = Map.of(
            "animation_data", animationData,
            "format", format,
            "quality", quality
        );

        String pythonServiceUrl = animationServiceUrl + "/export";
        logger.info("调用动画服务: {}", pythonServiceUrl);

        Map<String, String> response = restTemplate.postForObject(pythonServiceUrl, request, Map.class);

        if (response != null && response.containsKey("video_path")) {
            String videoPath = response.get("video_path");
            File videoFile = new File(videoPath);
            if (videoFile.exists()) {
                try (FileInputStream fis = new FileInputStream(videoFile)) {
                    byte[] bytes = fis.readAllBytes();
                    logger.info("动画导出成功，文件大小: {} bytes", bytes.length);
                    return bytes;
                }
            }
        }

        throw new IOException("动画导出失败");
    }
}
