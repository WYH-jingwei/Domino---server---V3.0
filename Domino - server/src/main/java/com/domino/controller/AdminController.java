package com.domino.controller;

import com.domino.entity.User;
import com.domino.mapper.FavoriteMapper;
import com.domino.mapper.QueryHistoryMapper;
import com.domino.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 * 提供管理员相关的API接口
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminController {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private QueryHistoryMapper queryHistoryMapper;
    
    @Autowired
    private FavoriteMapper favoriteMapper;

    /**
     * 获取所有用户列表
     * @return 用户列表
     */
    @GetMapping("/users")
    public List<User> getAllUsers() {
        // 注意：这里需要在UserMapper中添加selectAll方法
        return userMapper.selectAll();
    }

    /**
     * 修改用户角色
     * @param userId 用户ID
     * @param role 新角色
     * @return 影响行数
     */
    @PutMapping("/users/{userId}/role")
    public int updateUserRole(@PathVariable Long userId, @RequestBody Map<String, String> roleRequest) {
        return userMapper.updateRole(userId, roleRequest.get("role"));
    }

    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 新状态
     * @return 影响行数
     */
    @PutMapping("/users/{userId}/status")
    public int updateUserStatus(@PathVariable Long userId, @RequestBody Map<String, String> statusRequest) {
        return userMapper.updateStatus(userId, statusRequest.get("status"));
    }

    /**
     * 获取系统统计数据
     * @return 统计数据
     */
    @GetMapping("/stats")
    public Map<String, Object> getSystemStats() {
        // 获取总用户数
        int totalUsers = userMapper.getTotalUserCount();
        // 获取活跃用户数
        int activeUsers = userMapper.getActiveUserCount();
        // 获取总查询数
        int totalQueries = queryHistoryMapper.getTotalCount();
        // 获取总收藏数
        int totalFavorites = favoriteMapper.getTotalCount();
        
        return Map.of(
                "totalUsers", totalUsers,
                "activeUsers", activeUsers,
                "totalQueries", totalQueries,
                "totalFavorites", totalFavorites
        );
    }
    
    /**
     * 删除用户
     * @param userId 用户ID
     * @return 影响行数
     */
    @DeleteMapping("/users/{userId}")
    public int deleteUser(@PathVariable Long userId) {
        return userMapper.delete(userId);
    }
}
