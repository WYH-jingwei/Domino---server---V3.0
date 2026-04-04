package com.domino.controller;

import com.domino.entity.User;
import com.domino.security.JwtTokenProvider;
import com.domino.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理登录和注册请求
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    // 1. 删掉Spring Security认证管理器（不再使用）
    // @Autowired
    // private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserService userService;

    /**
     * 登录请求DTO
     */
    static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    /**
     * 登录响应DTO
     */
    static class LoginResponse {
        private String token;
        private String username;
        private Long id;

        public LoginResponse(String token, String username, Long id) {
            this.token = token;
            this.username = username;
            this.id = id;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }
    }

    /**
     * 用户登录接口（修改为明文验证）
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        // 2. 调用UserService的明文登录验证方法
        User user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());

        // 3. 验证失败返回错误
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户名或密码错误，或用户状态异常"));
        }

        // 4. 生成JWT令牌（复用原有逻辑，基于用户名生成）
        // 注意：这里简化生成Token，仅传入用户名即可
        String jwt = tokenProvider.generateTokenByUsername(user.getUsername());

        // 5. 返回令牌和用户信息
        return ResponseEntity.ok(new LoginResponse(jwt, user.getUsername(), user.getId()));
        
    }

    /**
     * 注册请求DTO
     */
    static class RegisterRequest {
        private String username;
        private String password;
        private String email;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    /**
     * 用户注册接口（已适配UserService的明文保存）
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (userService.getUserByUsername(registerRequest.getUsername()) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "用户名已存在"));
        }

        // 创建新用户
        try {
            User user = new User();
            user.setUsername(registerRequest.getUsername());
            user.setPassword(registerRequest.getPassword());
            user.setEmail(registerRequest.getEmail());

            if (userService.register(user)) {
                return ResponseEntity.ok(Map.of("message", "用户注册成功"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "注册失败，邮箱可能已被使用"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}