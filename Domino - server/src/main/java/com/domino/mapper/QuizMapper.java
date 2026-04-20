package com.domino.mapper;

import com.domino.modules.quiz.QuizQuestion;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface QuizMapper {

    @Select("SELECT id, question_type AS questionType, word, uk_phonetic AS ukPhonetic, " +
            "us_phonetic AS usPhonetic, correct_answer AS correctAnswer, " +
            "option_a AS optionA, option_b AS optionB, option_c AS optionC, option_d AS optionD, " +
            "difficulty, points_reward AS pointsReward " +
            "FROM quiz_questions WHERE difficulty = #{difficulty} ORDER BY RAND() LIMIT #{limit}")
    List<Map<String, Object>> findByDifficulty(@Param("difficulty") int difficulty, @Param("limit") int limit);

    @Select("SELECT id, question_type AS questionType, word, uk_phonetic AS ukPhonetic, " +
            "us_phonetic AS usPhonetic, correct_answer AS correctAnswer, " +
            "option_a AS optionA, option_b AS optionB, option_c AS optionC, option_d AS optionD, " +
            "difficulty, points_reward AS pointsReward " +
            "FROM quiz_questions ORDER BY RAND() LIMIT #{limit}")
    List<Map<String, Object>> findRandom(@Param("limit") int limit);

    @Insert("INSERT INTO quiz_questions (question_type, word, uk_phonetic, us_phonetic, " +
            "correct_answer, option_a, option_b, option_c, option_d, difficulty, points_reward) " +
            "VALUES (#{questionType}, #{word}, #{ukPhonetic}, #{usPhonetic}, " +
            "#{correctAnswer}, #{optionA}, #{optionB}, #{optionC}, #{optionD}, #{difficulty}, #{pointsReward})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertQuestion(QuizQuestion question);

    @Select("SELECT COUNT(*) FROM quiz_questions")
    int countQuestions();

    @Select("SELECT id, question_type AS questionType, word, uk_phonetic AS ukPhonetic, " +
            "us_phonetic AS usPhonetic, correct_answer AS correctAnswer, " +
            "option_a AS optionA, option_b AS optionB, option_c AS optionC, option_d AS optionD, " +
            "difficulty, points_reward AS pointsReward " +
            "FROM quiz_questions WHERE id = #{id}")
    Map<String, Object> findQuestionById(@Param("id") Long id);

    @Insert("INSERT INTO quiz_attempts (user_id, question_id, user_answer, is_correct, points_earned) " +
            "VALUES (#{userId}, #{questionId}, #{userAnswer}, #{isCorrect}, #{pointsEarned})")
    int insertAttempt(@Param("userId") Long userId,
                      @Param("questionId") Long questionId,
                      @Param("userAnswer") String userAnswer,
                      @Param("isCorrect") boolean isCorrect,
                      @Param("pointsEarned") int pointsEarned);

    @Select("SELECT COUNT(*) FROM quiz_attempts WHERE user_id = #{userId} AND is_correct = true")
    Integer countCorrectAnswers(@Param("userId") Long userId);

    @Select("SELECT COALESCE(SUM(points_earned), 0) FROM quiz_attempts WHERE user_id = #{userId}")
    Integer getTotalQuizPoints(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM quiz_attempts WHERE user_id = #{userId}")
    Integer countTotalAttempts(@Param("userId") Long userId);

    @Select("SELECT * FROM (" +
            "SELECT qa.*, q.word, q.question_type AS questionType, q.correct_answer AS correctAnswer " +
            "FROM quiz_attempts qa JOIN quiz_questions q ON qa.question_id = q.id " +
            "WHERE qa.user_id = #{userId} ORDER BY qa.created_at DESC LIMIT #{limit}) t")
    List<Map<String, Object>> getRecentAttempts(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT word, uk_phonetic AS ukPhonetic, us_phonetic AS usPhonetic, zh_definition AS zhDefinition " +
            "FROM phonetic_cache ORDER BY RAND() LIMIT #{limit}")
    List<Map<String, Object>> getRandomWordsForQuiz(@Param("limit") int limit);
}
