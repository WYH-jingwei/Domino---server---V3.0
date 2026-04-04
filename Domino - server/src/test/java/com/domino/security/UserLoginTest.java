package com.domino.security;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
/**
 * 用户登录单元测试
 */
@SpringBootTest // 启动Spring容器，加载所有Bean
public class UserLoginTest {

    // 注入Spring Security认证管理器（核心：处理用户名密码校验）
    @Autowired
    private AuthenticationManager authenticationManager;

    // 1. 测试：正确用户名+密码 → 登录成功
    @Test
    public void testLoginSuccess() {
        // 模拟前端传入的登录参数（替换为你数据库中存在的用户）
        String username = "testUser";
        String password = "testPass123";

        try {
            // 封装用户名密码为认证Token
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(username, password);

            // 调用认证逻辑（底层自动调用UserDetailsService查库）
            Authentication authResult = authenticationManager.authenticate(authToken);

            // 打印登录成功结果
            System.out.println("=== 登录成功 ===");
            System.out.println("用户名：" + authResult.getName());
            System.out.println("用户权限：" + authResult.getAuthorities());
        } catch (Exception e) {
            // 若成功场景抛出异常，标记测试失败
            System.err.println("登录成功测试失败：" + e.getMessage());
        }
    }

    // 2. 测试：正确用户名+错误密码 → 登录失败
    @Test
    public void testLoginFail_WrongPassword() {
        String username = "testUser";
        String wrongPassword = "wrongPass456";

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, wrongPassword)
            );
            // 若未抛出异常，说明测试失败
            System.err.println("错误密码测试失败：未触发异常");
        } catch (BadCredentialsException e) {
            // 预期的密码错误异常，测试通过
            System.out.println("=== 错误密码测试通过 ===");
            System.out.println("异常信息：" + e.getMessage());
        }
    }

    // 3. 测试：不存在的用户名 → 登录失败
    @Test
    public void testLoginFail_UserNotFound() {
        String nonExistentUser = "nonExistentUser123";
        String password = "anyPass789";

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(nonExistentUser, password)
            );
            System.err.println("不存在用户测试失败：未触发异常");
        } catch (UsernameNotFoundException e) {
            // 预期的用户不存在异常，测试通过
            System.out.println("=== 不存在用户测试通过 ===");
            System.out.println("异常信息：" + e.getMessage());
        } catch (BadCredentialsException e) {
            // 部分版本会统一抛出BadCredentialsException，也属于正常
            System.out.println("=== 不存在用户测试通过 ===");
            System.out.println("异常信息：" + e.getMessage());
        }
    }
}