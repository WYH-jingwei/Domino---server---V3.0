package com.domino.mapper;

import com.domino.entity.SrsItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SrsMapper {

    List<SrsItem> findDueOnOrBefore(@Param("userId") Long userId, @Param("date") LocalDate date);

    SrsItem findByUserAndWord(@Param("userId") Long userId, @Param("word") String word);

    int insert(SrsItem item);

    int updateSchedule(@Param("id") Long id,
                       @Param("intervalIndex") int intervalIndex,
                       @Param("nextReviewDate") LocalDate nextReviewDate);
}
