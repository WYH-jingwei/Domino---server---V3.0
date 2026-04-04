package com.domino.mapper;

import com.domino.entity.UserFavorite;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户收藏Mapper接口
 * 提供收藏相关的数据库操作
 */
@Mapper
public interface FavoriteMapper {
    /**
     * 根据ID查询收藏
     * @param id 收藏ID
     * @return 收藏信息
     */
    UserFavorite selectById(@Param("id") Long id);
    
    /**
     * 查询用户是否已收藏指定单词
     * @param userId 用户ID
     * @param word 单词
     * @return 收藏信息
     */
    UserFavorite selectByUserIdAndWord(@Param("userId") Long userId, @Param("word") String word);
    
    /**
     * 分页查询用户的收藏列表
     * @param userId 用户ID
     * @param category 分类（可选）
     * @return 收藏列表
     */
    Page<UserFavorite> selectByUserId(@Param("userId") Long userId, @Param("category") String category);
    
    /**
     * 插入收藏
     * @param favorite 收藏信息
     * @return 影响行数
     */
    int insert(UserFavorite favorite);
    
    /**
     * 更新收藏信息
     * @param favorite 收藏信息
     * @return 影响行数
     */
    int update(UserFavorite favorite);
    
    /**
     * 删除收藏
     * @param id 收藏ID
     * @param userId 用户ID
     * @return 影响行数
     */
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
    
    /**
     * 根据单词删除收藏
     * @param userId 用户ID
     * @param word 单词
     * @return 影响行数
     */
    int deleteByUserIdAndWord(@Param("userId") Long userId, @Param("word") String word);
    
    /**
     * 搜索收藏
     * @param userId 用户ID
     * @param keyword 搜索关键词
     * @return 分页的收藏列表
     */
    Page<UserFavorite> searchByKeyword(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    /**
     * 获取总收藏数
     * @return 总收藏数
     */
    @Select("SELECT COUNT(*) FROM user_favorites")
    int getTotalCount();

    @Select("SELECT * FROM user_favorites WHERE user_id = #{userId} ORDER BY created_time DESC")
    List<UserFavorite> listAllByUserId(@Param("userId") Long userId);
}