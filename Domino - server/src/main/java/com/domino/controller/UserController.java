package com.domino.controller;

import com.domino.entity.User;
import com.domino.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 * 处理用户信息、密码、订阅相关的HTTP请求
 * 登录/注册统一走 /api/auth 接口
 */
@RestController
@RequestMapping("/api/users")
@Validated // 开启参数校验
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户的信息（安全版，防止越权）
     * 前端无需传ID，自动从Token解析当前用户
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()") // 必须登录才能访问
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 从Security上下文获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User user = userService.getUserByUsername(currentUsername);

            if (user != null) {
                response.put("success", true);
                response.put("data", user);
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取指定用户信息（仅管理员/本人可访问）
     * @param id 用户ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable @NotNull(message = "用户ID不能为空") Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 权限校验：只能查自己的信息（管理员可扩展）
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User currentUser = userService.getUserByUsername(currentUsername);

            // 非本人且非管理员，禁止访问
            if (!currentUser.getId().equals(id) && !currentUser.getRole().equals("ADMIN")) {
                response.put("success", false);
                response.put("message", "无权限访问该用户信息");
                return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
            }

            User user = userService.getUserById(id);
            if (user != null) {
                response.put("success", true);
                response.put("data", user);
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 更新当前登录用户的基本信息
     * @param user 更新后的用户信息（不含ID/密码）
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> updateCurrentUser(@Valid @RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User currentUser = userService.getUserByUsername(currentUsername);

            // 强制绑定当前用户ID，防止篡改
            user.setId(currentUser.getId());
            // 禁止修改用户名/密码（单独接口处理）
            user.setUsername(currentUser.getUsername());
            user.setPassword(currentUser.getPassword());

            boolean success = userService.updateUser(user);
            if (success) {
                response.put("success", true);
                response.put("message", "更新成功");
                response.put("data", userService.getUserById(currentUser.getId())); // 返回最新信息
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "更新失败");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 修改当前登录用户的密码
     */
    @PostMapping("/me/change-pwd")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> changePassword(
            @RequestBody @Valid ChangePwdRequest changePwdRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User currentUser = userService.getUserByUsername(currentUsername);

            // 调用service修改密码
            boolean success = userService.changePassword(
                    currentUser.getId(),
                    changePwdRequest.getOldPwd(),
                    changePwdRequest.getNewPwd()
            );

            if (success) {
                response.put("success", true);
                response.put("message", "密码修改成功，请重新登录");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "原密码错误");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "密码修改失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 更新当前登录用户的订阅类型
     */
    @PutMapping("/me/subscription")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> updateSubscription(
            @RequestBody @Valid SubscriptionRequest subscriptionRequest) {
        Map<String, Object> response = new HashMap<>();

        try {
            // 获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User currentUser = userService.getUserByUsername(currentUsername);

            boolean success = userService.updateSubscriptionType(
                    currentUser.getId(),
                    subscriptionRequest.getSubscriptionType()
            );

            if (success) {
                response.put("success", true);
                response.put("message", "订阅更新成功");
                // 返回更新后的用户信息
                response.put("data", userService.getUserById(currentUser.getId()));
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "订阅更新失败");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 密码修改请求DTO（参数校验）
    static class ChangePwdRequest {
        @NotBlank(message = "原密码不能为空")
        private String oldPwd;

        @NotBlank(message = "新密码不能为空")
        @jakarta.validation.constraints.Size(min = 6, message = "新密码长度不能少于6位")
        private String newPwd;

        public String getOldPwd() {
            return oldPwd;
        }

        public void setOldPwd(String oldPwd) {
            this.oldPwd = oldPwd;
        }

        public String getNewPwd() {
            return newPwd;
        }

        public void setNewPwd(String newPwd) {
            this.newPwd = newPwd;
        }
    }

    // 订阅更新请求DTO（参数校验）
    static class SubscriptionRequest {
        @NotBlank(message = "订阅类型不能为空")
        private String subscriptionType;

        public String getSubscriptionType() {
            return subscriptionType;
        }

        public void setSubscriptionType(String subscriptionType) {
            this.subscriptionType = subscriptionType;
        }
    }
    
    /**
     * 获取用户统计数据
     */
    @GetMapping("/me/stats")
    @PreAuthorize("isAuthenticated()") // 必须登录才能访问
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 从Security上下文获取当前登录用户
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String currentUsername = authentication.getName();
            User user = userService.getUserByUsername(currentUsername);

            if (user != null) {
                // 获取用户统计数据
                Map<String, Integer> stats = userService.getUserStats(user.getId());
                response.put("success", true);
                response.put("data", stats);
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                response.put("success", false);
                response.put("message", "用户不存在");
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "查询失败: " + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}