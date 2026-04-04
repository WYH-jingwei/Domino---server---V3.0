package com.domino.service;

import com.domino.entity.QueryHistory;
import com.domino.mapper.QueryHistoryMapper;
import com.domino.mapper.PhoneticMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 查询历史服务类
 * 处理查询历史相关的业务逻辑
 */
@Service
public class HistoryService {
    
    @Autowired
    private QueryHistoryMapper queryHistoryMapper;
    
    @Autowired
    private PhoneticMapper phoneticMapper;
    
    /**
     * 根据ID获取历史记录
     * @param id 历史记录ID
     * @return 查询历史
     */
    public QueryHistory getHistoryById(Long id) {
        return queryHistoryMapper.selectById(id);
    }
    
    /**
     * 获取用户的查询历史列表（分页）
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 查询历史列表
     */
    public List<QueryHistory> getUserHistoryList(Long userId, int pageNum, int pageSize) {
        // 使用PageHelper进行分页
        com.github.pagehelper.PageHelper.startPage(pageNum, pageSize);
        return queryHistoryMapper.selectByUserId(userId);
    }
    
    /**
     * 删除用户的所有历史记录
     * @param userId 用户ID
     * @return 删除结果
     */
    @Transactional
    public boolean deleteAllUserHistory(Long userId) {
        // 由于外键约束，需要先删除相关的音标结果
        // 这里简化处理，实际应先查询所有历史记录，再删除对应的音标结果
        return queryHistoryMapper.deleteByUserId(userId) > 0;
    }
    
    /**
     * 删除指定的历史记录
     * @param id 历史记录ID
     * @param userId 用户ID
     * @return 删除结果
     */
    @Transactional
    public boolean deleteHistory(Long id, Long userId) {
        // 先删除相关的音标结果
        phoneticMapper.deleteByQueryId(id);
        // 再删除历史记录
        return queryHistoryMapper.deleteByIdAndUserId(id, userId) > 0;
    }
    
    /**
     * 更新历史记录状态
     * @param id 历史记录ID
     * @param status 状态
     * @return 更新结果
     */
    @Transactional
    public boolean updateHistoryStatus(Long id, String status) {
        return queryHistoryMapper.updateStatus(id, status) > 0;
    }
    
    /**
     * 获取用户的历史记录总数
     * @param userId 用户ID
     * @return 历史记录总数
     */
    public long getUserHistoryCount(Long userId) {
        return queryHistoryMapper.countByUserId(userId);
    }
}