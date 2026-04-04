package com.domino.mapper;

import com.domino.dto.WordbookExportRow;
import com.domino.entity.PhoneticResult;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 音标结果Mapper接口
 * 提供音标查询结果相关的数据库操作
 */
@Mapper
public interface PhoneticMapper {
    /**
     * 根据ID查询音标结果
     * @param id 结果ID
     * @return 音标结果
     */
    PhoneticResult selectById(@Param("id") Long id);
    
    /**
     * 根据查询ID查询音标结果列表
     * @param queryId 查询记录ID
     * @return 音标结果列表
     */
    List<PhoneticResult> selectByQueryId(@Param("queryId") Long queryId);
    
    /**
     * 批量插入音标结果
     * @param results 音标结果列表
     * @return 影响行数
     */
    int batchInsert(@Param("results") List<PhoneticResult> results);
    
    /**
     * 更新音标结果
     * @param result 音标结果信息
     * @return 影响行数
     */
    int update(PhoneticResult result);
    
    /**
     * 根据查询ID删除音标结果
     * @param queryId 查询记录ID
     * @return 影响行数
     */
    int deleteByQueryId(@Param("queryId") Long queryId);
    
    /**
     * 搜索音标结果
     * @param userId 用户ID
     * @param keyword 搜索关键词
     * @return 分页的音标结果列表
     */
    Page<PhoneticResult> searchByKeyword(@Param("userId") Long userId, @Param("keyword") String keyword);

    /**
     * 用户查询历史对应的单词本导出行（单词、音标、释义、查询时间）
     */
    List<WordbookExportRow> selectWordbookRowsFromHistory(@Param("userId") Long userId);

    /**
     * 按时间区间导出历史单词本
     */
    List<WordbookExportRow> selectWordbookRowsFromHistoryRange(
            @Param("userId") Long userId,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);
}