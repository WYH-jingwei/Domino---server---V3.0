package com.domino.mapper;

import com.domino.entity.PhoneticCache;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

/**
 * 音标缓存Mapper
 * 用于管理音标缓存的数据库操作
 */
@Mapper
public interface PhoneticCacheMapper {

    @Insert("INSERT INTO phonetic_cache (word, uk_phonetic, us_phonetic, audio_url, uk_audio, us_audio, en_definition, zh_definition, confidence_score, source, created_at, updated_at, access_count) " +
            "VALUES (#{word}, #{ukPhonetic}, #{usPhonetic}, #{audioUrl}, #{ukAudio}, #{usAudio}, #{enDefinition}, #{zhDefinition}, #{confidenceScore}, #{source}, #{createdAt}, #{updatedAt}, #{accessCount})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PhoneticCache cache);

    @Select("SELECT * FROM phonetic_cache WHERE word = #{word}")
    PhoneticCache findByWord(String word);

    @Update("UPDATE phonetic_cache SET uk_phonetic = #{ukPhonetic}, us_phonetic = #{usPhonetic}, audio_url = #{audioUrl}, " +
            "uk_audio = #{ukAudio}, us_audio = #{usAudio}, " +
            "en_definition = #{enDefinition}, zh_definition = #{zhDefinition}, " +
            "confidence_score = #{confidenceScore}, source = #{source}, updated_at = #{updatedAt}, access_count = access_count + 1 " +
            "WHERE word = #{word}")
    int update(PhoneticCache cache);

    @Update("UPDATE phonetic_cache SET access_count = access_count + 1, updated_at = #{updatedAt} WHERE word = #{word}")
    int incrementAccessCount(@Param("word") String word, @Param("updatedAt") LocalDateTime updatedAt);

    @Update("UPDATE phonetic_cache SET zh_definition = #{zhDefinition}, updated_at = #{updatedAt} WHERE word = #{word}")
    int updateZhDefinition(@Param("word") String word, @Param("zhDefinition") String zhDefinition, @Param("updatedAt") LocalDateTime updatedAt);

    @Select("SELECT COUNT(*) FROM phonetic_cache")
    int count();
}
