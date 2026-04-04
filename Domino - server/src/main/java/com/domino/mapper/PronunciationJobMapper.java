package com.domino.mapper;

import com.domino.entity.PronunciationJobEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PronunciationJobMapper {

    int insert(PronunciationJobEntity job);

    PronunciationJobEntity findById(@Param("id") String id);

    int updateScores(PronunciationJobEntity job);
}
