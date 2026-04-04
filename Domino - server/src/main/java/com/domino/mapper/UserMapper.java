package com.domino.mapper;

import com.domino.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 * 提供用户相关的数据库操作
 */
@Mapper
public interface UserMapper {
    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User selectById(@Param("id") Long id);
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    User selectByEmail(@Param("email") String email);
    
    /**
     * 插入用户
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int update(User user);
    
    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 更新最后登录时间
     * @param id 用户ID
     * @return 影响行数
     */
    int updateLastLoginTime(@Param("id") Long id);
    
    /**
     * 更新订阅类型
     * @param id 用户ID
     * @param subscriptionType 订阅类型
     * @return 影响行数
     */
    int updateSubscriptionType(@Param("id") Long id, @Param("subscriptionType") String subscriptionType);

    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新用户角色（可选）
     */
    int updateRole(@Param("id") Long id, @Param("role") String role);
    
    /**
     * 获取用户统计数据
     * @param userId 用户ID
     * @return 包含统计数据的Map
     */
    Map<String, Integer> getUserStats(@Param("userId") Long userId);

    /**
     * 获取所有用户列表
     * @return 用户列表
     */
    List<User> selectAll();
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    int delete(@Param("id") Long id);
    
    /**
     * 获取活跃用户数
     * @return 活跃用户数
     */
    @Select("SELECT COUNT(*) FROM users WHERE status = 'ACTIVE'")
    int getActiveUserCount();
    
    /**
     * 获取总用户数
     * @return 总用户数
     */
    @Select("SELECT COUNT(*) FROM users")
    int getTotalUserCount();
}