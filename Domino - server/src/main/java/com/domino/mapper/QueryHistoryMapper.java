package com.domino.mapper;

import com.domino.entity.QueryHistory;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 查询历史Mapper接口
 * 提供查询历史相关的数据库操作
 */
@Mapper
public interface QueryHistoryMapper {
    /**
     * 根据ID查询历史记录
     * @param id 历史记录ID
     * @return 查询历史
     */
    QueryHistory selectById(@Param("id") Long id);
    
    /**
     * 分页查询用户的查询历史
     * @param userId 用户ID
     * @return 查询历史列表
     */
    Page<QueryHistory> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户的查询历史总数
     * @param userId 用户ID
     * @return 查询历史总数
     */
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 插入查询历史
     * @param history 查询历史信息
     * @return 影响行数
     */
    int insert(QueryHistory history);
    
    /**
     * 更新查询历史状态
     * @param id 历史记录ID
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);
    
    /**
     * 更新处理时间
     * @param id 历史记录ID
     * @param processingTime 处理时间
     * @return 影响行数
     */
    int updateProcessingTime(@Param("id") Long id, @Param("processingTime") Long processingTime);
    
    /**
     * 根据用户ID删除历史记录
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByUserId(@Param("userId") Long userId);
    
    /**
     * 删除指定的历史记录
     * @param id 历史记录ID
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    // QueryHistoryMapper.java
    @Select("SELECT COUNT(1) FROM query_history WHERE id = #{queryId} AND user_id = #{userId}")
    int checkQueryOwner(@Param("queryId") Long queryId, @Param("userId") Long userId);
    
    /**
     * 获取总查询数
     * @return 总查询数
     */
    @Select("SELECT COUNT(*) FROM query_history")
    int getTotalCount();
}