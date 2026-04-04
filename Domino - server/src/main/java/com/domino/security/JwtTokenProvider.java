package com.domino.security;

import io.jsonwebtoken.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT令牌提供者
 * 负责生成和验证JWT令牌
 */
@Component
public class JwtTokenProvider {

    @Value("${app.jwtSecret:your-secret-key}")
    private String jwtSecret;

    @Value("${app.jwtExpirationInMs:3600000}")
    private int jwtExpirationInMs;

    /**
     * 从令牌中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    /**
     * 从令牌中获取过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    /**
     * 从令牌中获取指定的声明
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 从令牌中获取所有声明
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder().setSigningKey(jwtSecret.getBytes()).build().parseClaimsJws(token).getBody();
    }

    /**
     * 检查令牌是否过期
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    /**
     * 生成令牌（原有方法，保留用于兼容）
     */
    public String generateToken(Authentication authentication) {
        // 可以从authentication中获取用户信息并添加到令牌中
        String username = authentication.getName();

        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationInMs))
                .signWith(SignatureAlgorithm.HS512, jwtSecret.getBytes())
                .compact();
    }

    /**
     * 新增：根据用户名直接生成令牌（适配明文登录逻辑）
     * @param username 用户名
     * @return JWT令牌
     */
    public String generateTokenByUsername(String username) {
        // 复用原有Token生成逻辑，仅直接传入用户名
        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username) // 用户名作为Token主题
                .setIssuedAt(new Date(System.currentTimeMillis())) // 签发时间
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationInMs)) // 过期时间
                .signWith(SignatureAlgorithm.HS512, jwtSecret.getBytes()) // 签名
                .compact();
    }

    /**
     * 验证令牌
     */
    public Boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(jwtSecret.getBytes()).build().parseClaimsJws(token);
            return !isTokenExpired(token);
        } catch (SignatureException ex) {
            // 签名验证失败
        } catch (MalformedJwtException ex) {
            // 令牌格式错误
        } catch (ExpiredJwtException ex) {
            // 令牌过期
        } catch (UnsupportedJwtException ex) {
            // 不支持的令牌类型
        } catch (IllegalArgumentException ex) {
            // 令牌参数非法
        }
        return false;
    }
}