package com.domino.mapper;

import com.domino.dto.RewardLedgerRow;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface RewardMapper {

    @Select("SELECT COALESCE(points, 0) FROM user_reward_balance WHERE user_id = #{userId}")
    Long findBalance(@Param("userId") Long userId);

    @Insert("INSERT INTO user_reward_balance (user_id, points) VALUES (#{userId}, #{points})")
    int insertBalance(@Param("userId") Long userId, @Param("points") long points);

    @org.apache.ibatis.annotations.Update("UPDATE user_reward_balance SET points = points + #{delta} WHERE user_id = #{userId}")
    int addPoints(@Param("userId") Long userId, @Param("delta") int delta);

    @Insert("INSERT INTO reward_ledger (idempotency_key, user_id, event_type, points) VALUES (#{key}, #{userId}, #{eventType}, #{points})")
    int insertLedger(@Param("key") String key,
                     @Param("userId") Long userId,
                     @Param("eventType") String eventType,
                     @Param("points") int points);

    @Select("SELECT idempotency_key AS idempotencyKey, event_type AS eventType, points, created_at AS createdAt " +
            "FROM reward_ledger WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<RewardLedgerRow> listLedger(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT u.id AS userId, u.username, COALESCE(rb.points, 0) AS points " +
            "FROM users u LEFT JOIN user_reward_balance rb ON u.id = rb.user_id " +
            "WHERE u.status = 'active' ORDER BY points DESC, u.created_time ASC LIMIT #{limit}")
    List<Map<String, Object>> getLeaderboard(@Param("limit") int limit);

    @Select("SELECT COUNT(*) + 1 FROM user_reward_balance rb " +
            "WHERE (rb.points > (SELECT COALESCE(points, 0) FROM user_reward_balance WHERE user_id = #{userId})) OR " +
            "(rb.points = (SELECT COALESCE(points, 0) FROM user_reward_balance WHERE user_id = #{userId}) AND rb.user_id < #{userId})")
    Integer getUserRank(@Param("userId") Long userId);
}
