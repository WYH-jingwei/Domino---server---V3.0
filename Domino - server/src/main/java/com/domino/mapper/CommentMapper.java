package com.domino.mapper;

import com.domino.entity.CommentEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    List<CommentEntity> findByTarget(@Param("targetType") String targetType, @Param("targetId") String targetId);

    int insert(CommentEntity comment);

    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);
}
