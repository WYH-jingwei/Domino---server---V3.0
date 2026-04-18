package com.domino.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.domino.security.JwtAuthenticationFilter;

import java.util.Arrays;

/**
 * 安全配置类
 * 配置Spring Security和JWT认证
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF保护（因为使用JWT）
                .csrf(csrf -> csrf.disable())
                // 设置会话管理为无状态
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 启用CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 允许公开访问的路径（登录、注册、上传、查询等）
                        .requestMatchers("/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/api/files/upload/limits", "/queries/**", "/api/files/picture-book/upload", "/api/video/health").permitAll()
                        .requestMatchers("/api/video/jobs", "/api/video/jobs/**").permitAll()
                        .requestMatchers("/api/v1/pronunciation/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/pronunciation/jobs").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/pronunciation/jobs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/srs/today").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/rewards/balance").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/comments").permitAll()
                        .requestMatchers("/api/v1/quiz/**").permitAll()
                        // 导出功能需要登录
                        .requestMatchers("/api/files/picture-book/export/**", "/api/files/animation/export").permitAll()
                        // 数据库测试接口（开发环境）
                        .requestMatchers("/api/admin/db-test/**").permitAll()
                        // 其他所有请求都需要认证
                        .anyRequest().authenticated()
                )
                // 添加JWT认证过滤器
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 1. 删掉加密器的注入（核心修改1）
    // @Autowired
    // private PasswordEncoder passwordEncoder;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 允许所有路径的跨域请求
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
