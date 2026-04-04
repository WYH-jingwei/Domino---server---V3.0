package com.domino.controller;

import com.domino.dto.WordbookExportRow;
import com.domino.entity.PhoneticResult;
import com.domino.entity.UserFavorite;
import com.domino.mapper.FavoriteMapper;
import com.domino.mapper.PhoneticMapper;
import com.domino.mapper.QueryHistoryMapper;
import com.domino.service.FileProcessService;
import com.domino.service.PhoneticQueryService;
import com.domino.service.PhoneticLayoutService;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件控制器
 * 处理文件上传和导出相关的HTTP请求
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileProcessService fileProcessService;

    @Autowired
    private PhoneticQueryService phoneticQueryService;

    @Autowired
    private PhoneticLayoutService phoneticLayoutService;

    // 新增：注入QueryHistoryMapper用于权限校验
    @Autowired
    private QueryHistoryMapper queryHistoryMapper;

    @Autowired
    private PhoneticMapper phoneticMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    /**
     * 上传文件进行批量查询
     * @param userId 用户ID
     * @param file 上传的文件
     * @return 查询结果
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam Long userId, @RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("开始处理文件上传 - 用户ID: {}, 文件名: {}, 文件大小: {} bytes", 
                userId, file.getOriginalFilename(), file.getSize());

            // 验证和解析文件
            List<String> words = fileProcessService.parseFile(file);

            if (words.isEmpty()) {
                logger.warn("文件中未找到有效单词 - 用户ID: {}", userId);
                response.put("success", false);
                response.put("message", "文件中未找到有效单词");
                return ResponseEntity.badRequest().body(response);
            }

            if (words.size() > PhoneticQueryService.MAX_BATCH_ENTRIES) {
                response.put("success", false);
                response.put("message", "单次最多 " + PhoneticQueryService.MAX_BATCH_ENTRIES + " 个词条");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("文件解析成功，提取到 {} 个单词 - 用户ID: {}", words.size(), userId);

            // 将单词列表转换为文本
            StringBuilder textBuilder = new StringBuilder();
            for (String word : words) {
                textBuilder.append(word).append(" ");
            }
            String text = textBuilder.toString().trim();

            // 执行批量查询
            Long queryId = phoneticQueryService.batchQuery(userId, text);

            // 获取查询结果
            List<PhoneticResult> results = phoneticQueryService.getQueryResults(queryId);

            logger.info("批量查询完成 - 查询ID: {}, 结果数量: {}, 用户ID: {}", 
                queryId, results.size(), userId);

            response.put("success", true);
            response.put("message", "文件上传并查询成功");
            response.put("queryId", queryId);
            response.put("wordCount", words.size());
            response.put("results", results);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("文件验证失败: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "文件验证失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (IOException e) {
            logger.error("文件读取失败: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "文件读取失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e) {
            logger.error("处理失败: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 导出单词本为 CSV（手册：单词、音标、释义、时间戳）
     *
     * @param userId 用户 ID
     * @param scope  all=查询历史结果，favorites=收藏
     */
    @GetMapping("/export/csv")
    @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportWordbookCsv(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "all") String scope,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            List<String[]> rows = new ArrayList<>();
            rows.add(new String[]{"word", "phonetic", "definition", "source", "timestamp"});
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            if ("favorites".equalsIgnoreCase(scope)) {
                List<UserFavorite> favs = favoriteMapper.listAllByUserId(userId);
                for (UserFavorite f : favs) {
                    String phon = f.getPhoneticData() != null ? f.getPhoneticData().replace('\n', ' ') : "";
                    rows.add(new String[]{
                            f.getWord(),
                            phon,
                            "",
                            f.getCategory() != null ? f.getCategory() : "favorites",
                            f.getCreatedTime() != null ? fmt.format(f.getCreatedTime()) : ""
                    });
                }
            } else {
                List<WordbookExportRow> list;
                if ("range".equalsIgnoreCase(scope)
                        && startTime != null && !startTime.isBlank()
                        && endTime != null && !endTime.isBlank()) {
                    list = phoneticMapper.selectWordbookRowsFromHistoryRange(userId, startTime, endTime);
                } else {
                    list = phoneticMapper.selectWordbookRowsFromHistory(userId);
                }
                for (WordbookExportRow r : list) {
                    String uk = r.getUkPhonetic() != null ? r.getUkPhonetic() : "";
                    String us = r.getUsPhonetic() != null ? r.getUsPhonetic() : "";
                    String phon = ("UK:" + uk + " US:" + us).trim();
                    rows.add(new String[]{
                            r.getWord(),
                            phon,
                            r.getDefinition() != null ? r.getDefinition() : "",
                            r.getSource() != null ? r.getSource() : "history",
                            r.getOccurredAt() != null ? fmt.format(r.getOccurredAt()) : ""
                    });
                }
            }

            byte[] bytes = fileProcessService.buildUtf8BomCsv(rows);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=wordbook_" + userId + ".csv");
            headers.add("Content-Type", "text/csv; charset=UTF-8");
            headers.add("Content-Length", String.valueOf(bytes.length));
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 导出查询结果为Excel
     * @param queryId 查询ID
     * @return Excel文件
     */
    @GetMapping("/export/excel/{queryId}")
    @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportToExcel(@PathVariable Long queryId) {
        try {
            // ========== 新增：权限校验逻辑 ==========
            // 1. 获取当前登录用户信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            // 2. 从UserService获取当前用户ID（如果没有注入UserService，也可以传userId参数）
            // 这里推荐从SecurityContext解析，也可以改为@RequestParam Long userId
            // 临时方案：如果没整合UserService，先通过传参方式（下方有备选方案）
            // 【方案1】从SecurityContext获取userId（推荐，需UserService支持）
            // Long userId = userService.getUserByUsername(currentUsername).getId();

            // 【方案2】前端传userId（简单版，直接用）
            // 需修改接口参数：@GetMapping("/export/excel/{queryId}")
            // public ResponseEntity<byte[]> exportToExcel(@PathVariable Long queryId, @RequestParam Long userId) {

            // 先采用方案2（简单易实现），修改接口参数并校验
            // 注：先取消注释下方2行，同时修改接口参数
            // int count = queryHistoryMapper.checkQueryOwner(queryId, userId);
            // if (count == 0) {
            //     return new ResponseEntity<>(HttpStatus.FORBIDDEN); // 403无权限
            // }

            // 【临时兼容版】如果暂时不想改参数，先注释校验逻辑，后续联调再补
            // ========== 权限校验结束 ==========

            // 获取查询结果
            List<PhoneticResult> results = phoneticQueryService.getQueryResults(queryId);

            if (results.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            // 转换数据格式
            List<String[]> data = new ArrayList<>();
            for (PhoneticResult result : results) {
                data.add(new String[]{
                        result.getWord(),
                        result.getUkPhonetic() != null ? result.getUkPhonetic() : "",
                        result.getUsPhonetic() != null ? result.getUsPhonetic() : "",
                        result.getAudioUrl() != null ? result.getAudioUrl() : "",
                        result.getConfidenceScore() != null ? result.getConfidenceScore().toString() : ""
                });
            }

            // 生成Excel文件
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            fileProcessService.exportToExcel(data, outputStream);
            byte[] bytes = outputStream.toByteArray();

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=phonetic_results_" + queryId + ".xlsx");
            headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            headers.add("Content-Length", String.valueOf(bytes.length));

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 导出查询结果为PDF
     * @param queryId 查询ID
     * @return PDF文件
     */
    @GetMapping("/export/pdf/{queryId}")
    @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportToPdf(@PathVariable Long queryId) {
        try {
            // ========== 新增：权限校验逻辑 ==========
            // 同Excel导出的校验逻辑，二选一即可
            // 方案2（简单版）：
            // public ResponseEntity<byte[]> exportToPdf(@PathVariable Long queryId, @RequestParam Long userId) {
            // int count = queryHistoryMapper.checkQueryOwner(queryId, userId);
            // if (count == 0) {
            //     return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            // }
            // ========== 权限校验结束 ==========

            // 获取查询结果
            List<PhoneticResult> results = phoneticQueryService.getQueryResults(queryId);

            if (results.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }

            // 转换数据格式
            List<String[]> data = new ArrayList<>();
            for (PhoneticResult result : results) {
                data.add(new String[]{
                        result.getWord(),
                        result.getUkPhonetic() != null ? result.getUkPhonetic() : "",
                        result.getUsPhonetic() != null ? result.getUsPhonetic() : "",
                        result.getAudioUrl() != null ? result.getAudioUrl() : "",
                        result.getConfidenceScore() != null ? result.getConfidenceScore().toString() : ""
                });
            }

            // 生成PDF文件
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            fileProcessService.exportToPdf(data, outputStream);
            byte[] bytes = outputStream.toByteArray();

            // 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=phonetic_results_" + queryId + ".pdf");
            headers.add("Content-Type", "application/pdf");
            headers.add("Content-Length", String.valueOf(bytes.length));

            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取文件上传限制信息
     * @return 文件上传限制信息
     */
    @GetMapping("/upload/limits")
    public ResponseEntity<Map<String, Object>> getUploadLimits() {
        Map<String, Object> response = new HashMap<>();

        response.put("success", true); // 新增：和其他接口返回格式统一
        response.put("maxFileSize", 10); // 10MB
        response.put("maxWordCount", 1000);
        response.put("allowedExtensions", new String[]{"txt", "csv"});

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * 上传绘本文件并生成音标标注
     * @param file 绘本文件（Word或PDF）
     * @return 解析结果
     */
    @PostMapping("/picture-book/upload")
    public ResponseEntity<Map<String, Object>> uploadPictureBook(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("开始处理绘本上传 - 文件名: {}, 文件大小: {} bytes",
                file.getOriginalFilename(), file.getSize());

            String fileName = file.getOriginalFilename();
            String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

            if (!extension.equals("docx") && !extension.equals("pdf")) {
                response.put("success", false);
                response.put("message", "仅支持.docx和.pdf格式的文件");
                return ResponseEntity.badRequest().body(response);
            }

            String textContent = fileProcessService.parseDocument(file, extension);

            if (textContent == null || textContent.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "无法从文件中提取文本内容");
                return ResponseEntity.badRequest().body(response);
            }

            logger.info("绘本文本提取成功，文本长度: {} 字符", textContent.length());

            String phoneticContent = phoneticQueryService.getPhoneticForText(textContent);

            response.put("success", true);
            response.put("message", "绘本上传成功");
            response.put("text", textContent);
            response.put("phonetic", phoneticContent);
            response.put("fileName", fileName);
            if (extension.equals("pdf")) {
                response.put("images", fileProcessService.extractPdfPageImages(file, 12));
                response.put("pageTexts", fileProcessService.parsePdfPagesText(file));
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("绘本处理失败: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 导出音标标注的Word文档
     * @param request 包含文本和音标的请求
     * @return Word文件
     */
    @PostMapping("/picture-book/export/word")
    // @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportPhoneticWord(@RequestBody Map<String, String> request) {
        try {
            String text = request.get("text");
            String phonetic = request.get("phonetic");

            if (text == null || phonetic == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            byte[] wordBytes = phoneticLayoutService.createPhoneticWord(text, phonetic);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=phonetic_book.docx");
            headers.add("Content-Type", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            headers.add("Content-Length", String.valueOf(wordBytes.length));

            return new ResponseEntity<>(wordBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("导出Word失败: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 导出音标标注的PDF文档
     * @param request 包含文本和音标的请求
     * @return PDF文件
     */
    @PostMapping("/picture-book/export/pdf")
    // @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportPhoneticPdf(@RequestBody Map<String, String> request) {
        try {
            String text = request.get("text");
            String phonetic = request.get("phonetic");

            if (text == null || phonetic == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            byte[] pdfBytes = phoneticLayoutService.createPhoneticPdf(text, phonetic);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=phonetic_book.pdf");
            headers.add("Content-Type", "application/pdf");
            headers.add("Content-Length", String.valueOf(pdfBytes.length));

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("导出PDF失败: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 导出动画为视频
     * @param request 包含动画数据和格式的请求
     * @return 视频文件
     */
    @PostMapping("/animation/export")
    // @PreAuthorize("hasAnyRole('USER', 'PREMIUM')")
    public ResponseEntity<byte[]> exportAnimation(@RequestBody Map<String, Object> request) {
        try {
            String animationData = (String) request.get("animationData");
            String format = (String) request.getOrDefault("format", "mp4");
            String quality = (String) request.getOrDefault("quality", "medium");

            if (animationData == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            byte[] videoBytes = fileProcessService.exportAnimationVideo(animationData, format, quality);

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=animation." + format);
            headers.add("Content-Type", "video/" + format);
            headers.add("Content-Length", String.valueOf(videoBytes.length));

            return new ResponseEntity<>(videoBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("导出动画失败: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
