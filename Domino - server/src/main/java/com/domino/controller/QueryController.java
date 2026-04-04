package com.domino.controller;

import com.domino.entity.PhoneticResult;
import com.domino.entity.QueryHistory;
import com.domino.entity.UserFavorite;
import com.domino.mapper.FavoriteMapper;
import com.domino.service.HistoryService;
import com.domino.service.PhoneticQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 查询控制器
 * 处理音标查询相关的HTTP请求
 */
@RestController
@RequestMapping("/queries")
public class QueryController {
    
    @Autowired
    private PhoneticQueryService phoneticQueryService;
    
    @Autowired
    private HistoryService historyService;
    
    @Autowired
    private FavoriteMapper favoriteMapper;
    
    /**
     * 批量查询音标
     * @param userId 用户ID（可选）
     * @param queryData 查询数据
     * @return 查询结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> batchQuery(@RequestParam(required = false) Long userId, @RequestBody Map<String, String> queryData) {
        Map<String, Object> response = new HashMap<>();
        
        String text = queryData.get("text");

        if (text == null || text.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "查询文本不能为空");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        try {
            List<String> entries = phoneticQueryService.parseBatchEntries(text);
            Long queryId = phoneticQueryService.batchQueryWithEntries(userId, text, entries);

            response.put("success", true);
            response.put("message", "查询成功");

            if (userId != null) {
                response.put("queryId", queryId);
            }

            List<PhoneticResult> results;
            if (queryId == null || queryId <= 0) {
                results = phoneticQueryService.queryEntryList(-1L, entries);
            } else {
                results = phoneticQueryService.getQueryResults(queryId);
            }

            response.put("data", results);
            response.put("results", results);

            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取查询结果
     * @param queryId 查询ID
     * @return 查询结果
     */
    @GetMapping("/{queryId}")
    public ResponseEntity<Map<String, Object>> getQueryResults(@PathVariable Long queryId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PhoneticResult> results = phoneticQueryService.getQueryResults(queryId);
            
            response.put("success", true);
            response.put("data", results);
            response.put("total", results.size());
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取结果失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 搜索音标结果
     * @param userId 用户ID
     * @param keyword 搜索关键词
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPhoneticResults(
            @RequestParam Long userId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PhoneticResult> results = phoneticQueryService.searchPhoneticResults(userId, keyword, pageNum, pageSize);
            
            response.put("success", true);
            response.put("data", results);
            response.put("total", results.size());
            response.put("pageNum", pageNum);
            response.put("pageSize", pageSize);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取用户的查询历史
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 查询历史列表
     */
    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getUserHistory(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<QueryHistory> historyList = historyService.getUserHistoryList(userId, pageNum, pageSize);
            
            response.put("success", true);
            response.put("data", historyList);
            response.put("total", historyService.getUserHistoryCount(userId));
            response.put("pageNum", pageNum);
            response.put("pageSize", pageSize);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取历史记录失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 删除查询历史
     * @param userId 用户ID
     * @param queryId 查询ID
     * @return 删除结果
     */
    @DeleteMapping("/{queryId}")
    public ResponseEntity<Map<String, Object>> deleteHistory(@RequestParam Long userId, @PathVariable Long queryId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = historyService.deleteHistory(queryId, userId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "删除成功");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "删除失败，记录不存在或无权限");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 删除单个历史记录（兼容前端调用）
     * @param userId 用户ID
     * @param historyId 历史记录ID
     * @return 删除结果
     */
    @DeleteMapping("/history/item")
    public ResponseEntity<Map<String, Object>> deleteHistoryItem(@RequestParam Long userId, @RequestParam Long historyId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = historyService.deleteHistory(historyId, userId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "删除成功");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "删除失败，记录不存在或无权限");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 清空用户所有历史记录
     * @param userId 用户ID
     * @return 清空结果
     */
    @DeleteMapping("/history")
    public ResponseEntity<Map<String, Object>> clearAllHistory(@RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = historyService.deleteAllUserHistory(userId);
            
            if (success) {
                response.put("success", true);
                response.put("message", "历史记录已清空");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "清空失败");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "清空失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 添加单词到收藏
     * @param userId 用户ID
     * @param favoriteData 收藏数据
     * @return 收藏结果
     */
    @PostMapping("/favorite")
    public ResponseEntity<Map<String, Object>> addFavorite(@RequestParam Long userId, @RequestBody Map<String, Object> favoriteData) {
        Map<String, Object> response = new HashMap<>();
        
        String word = (String) favoriteData.get("word");
        String phoneticData = (String) favoriteData.get("phoneticData");
        
        if (word == null || word.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "单词不能为空");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        
        try {
            // 检查是否已收藏
            UserFavorite existing = favoriteMapper.selectByUserIdAndWord(userId, word);
            if (existing != null) {
                response.put("success", false);
                response.put("message", "该单词已在收藏列表中");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            
            // 创建收藏记录
            UserFavorite favorite = new UserFavorite();
            favorite.setUserId(userId);
            favorite.setWord(word);
            favorite.setPhoneticData(phoneticData != null ? phoneticData : "{}");
            favorite.setCreatedTime(new Date());
            favorite.setCategory((String) favoriteData.getOrDefault("category", "默认"));
            favorite.setRemark((String) favoriteData.getOrDefault("remark", ""));
            
            favoriteMapper.insert(favorite);
            
            response.put("success", true);
            response.put("message", "收藏成功");
            response.put("data", favorite);
            
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "收藏失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取用户收藏列表
     * @param userId 用户ID
     * @param category 分类（可选）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 收藏列表
     */
    @GetMapping("/favorites")
    public ResponseEntity<Map<String, Object>> getUserFavorites(
            @RequestParam Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            com.github.pagehelper.PageHelper.startPage(pageNum, pageSize);
            com.github.pagehelper.Page<UserFavorite> favorites = favoriteMapper.selectByUserId(userId, category);
            
            response.put("success", true);
            response.put("data", favorites.getResult());
            response.put("total", favorites.getTotal());
            response.put("pageNum", pageNum);
            response.put("pageSize", pageSize);
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取收藏列表失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 删除收藏
     * @param userId 用户ID
     * @param word 单词
     * @return 删除结果
     */
    @DeleteMapping("/favorite")
    public ResponseEntity<Map<String, Object>> deleteFavorite(
            @RequestParam Long userId,
            @RequestParam String word) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (word == null || word.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "单词不能为空");
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        
        try {
            // 检查是否存在收藏
            UserFavorite existing = favoriteMapper.selectByUserIdAndWord(userId, word);
            if (existing == null) {
                response.put("success", false);
                response.put("message", "该单词不在收藏列表中");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            
            // 删除收藏
            int result = favoriteMapper.deleteByUserIdAndWord(userId, word);
            
            if (result > 0) {
                response.put("success", true);
                response.put("message", "取消收藏成功");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "取消收藏失败");
                return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "取消收藏失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}