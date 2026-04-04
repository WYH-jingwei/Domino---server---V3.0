package com.domino.service;

import com.domino.entity.User;
import com.domino.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

/**
 * 用户服务类
 * 处理用户相关的业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    public User getUserByEmail(String email) {
        return userMapper.selectByEmail(email);
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    @Transactional
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (getUserByUsername(user.getUsername()) != null) {
            return false;
        }

        // 检查邮箱是否已存在
        if (getUserByEmail(user.getEmail()) != null) {
            return false;
        }

        // 设置默认值
        user.setCreatedTime(new Date());
        user.setSubscriptionType("free");
        user.setStatus("active");
        user.setRole("USER");

        // 使用 BCrypt 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword().trim()));

        // 插入用户
        int result = userMapper.insert(user);
        return result > 0;
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    @Transactional
    public User login(String username, String password) {
        // 查询用户
        User user = getUserByUsername(username);

        if (user != null && "active".equals(user.getStatus())) {
            // 使用 BCrypt 验证密码
            if (passwordEncoder.matches(password, user.getPassword())) {
                // 更新最后登录时间
                userMapper.updateLastLoginTime(user.getId());
                return user;
            }
        }

        return null;
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新结果
     */
    @Transactional
    public boolean updateUser(User user) {
        int result = userMapper.update(user);
        return result > 0;
    }

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     * @return 更新结果
     */
    @Transactional
    public boolean updateUserStatus(Long id, String status) {
        int result = userMapper.updateStatus(id, status);
        return result > 0;
    }

    /**
     * 更新订阅类型
     * @param id 用户ID
     * @param subscriptionType 订阅类型
     * @return 更新结果
     */
    @Transactional
    public boolean updateSubscriptionType(Long id, String subscriptionType) {
        int result = userMapper.updateSubscriptionType(id, subscriptionType);
        return result > 0;
    }

    /**
     * 新增：修改用户密码
     * @param userId 用户ID
     * @param oldPwd 原密码（明文）
     * @param newPwd 新密码（明文）
     * @return 修改结果
     */
    @Transactional
    public boolean changePassword(Long userId, String oldPwd, String newPwd) {
        // 查询用户是否存在
        User user = getUserById(userId);
        if (user == null || !"active".equals(user.getStatus())) {
            return false;
        }

        // 使用 BCrypt 验证原密码
        if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
            return false;
        }

        // 使用 BCrypt 加密新密码
        String newPassword = passwordEncoder.encode(newPwd.trim());
        int result = userMapper.updatePassword(userId, newPassword);
        return result > 0;
    }

    /**
     * 新增：更新用户角色（仅管理员可用，可选）
     * @param userId 用户ID
     * @param role 角色（USER/ADMIN/PREMIUM）
     * @return 更新结果
     */
    @Transactional
    public boolean updateUserRole(Long userId, String role) {
        // 校验角色合法性
        if (!"USER".equals(role) && !"ADMIN".equals(role) && !"PREMIUM".equals(role)) {
            return false;
        }
        int result = userMapper.updateRole(userId, role);
        return result > 0;
    }
    
    /**
     * 获取用户统计数据
     * @param userId 用户ID
     * @return 包含统计数据的Map
     */
    public Map<String, Integer> getUserStats(Long userId) {
        return userMapper.getUserStats(userId);
    }
}