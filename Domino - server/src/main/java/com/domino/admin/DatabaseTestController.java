package com.domino.admin;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库测试接口（仅用于开发环境调试）
 */
@RestController
@RequestMapping("/api/admin/db-test")
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/users")
    public Map<String, Object> getAllUsers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT id, username, email, subscription_type, created_time, last_login_time, status, role FROM users");
            result.put("success", true);
            result.put("data", users);
            result.put("total", users.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }

    @GetMapping("/rewards")
    public Map<String, Object> getAllRewards() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> balances = jdbcTemplate.queryForList("SELECT * FROM user_reward_balance");
            result.put("success", true);
            result.put("balances", balances);
            result.put("total", balances.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }

    @GetMapping("/ledger")
    public Map<String, Object> getLedger() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> ledger = jdbcTemplate.queryForList(
                "SELECT * FROM reward_ledger ORDER BY created_at DESC LIMIT 20"
            );
            result.put("success", true);
            result.put("data", ledger);
            result.put("total", ledger.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 用户总数
            int userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
            
            // 有积分的用户数
            int rewardUserCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user_reward_balance WHERE points > 0", Integer.class);
            
            // 总积分发放
            Long totalPoints = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(points), 0) FROM user_reward_balance", Long.class);
            
            // 积分流水总数
            int ledgerCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reward_ledger", Integer.class);
            
            // 闯关题目数量
            int quizCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM quiz_questions", Integer.class);
            
            result.put("success", true);
            result.put("userCount", userCount);
            result.put("rewardUserCount", rewardUserCount);
            result.put("totalPoints", totalPoints);
            result.put("ledgerCount", ledgerCount);
            result.put("quizCount", quizCount);
            
            // 查询所有用户及其积分
            List<Map<String, Object>> userWithPoints = jdbcTemplate.queryForList(
                "SELECT u.id, u.username, u.email, u.status, COALESCE(rb.points, 0) as points " +
                "FROM users u LEFT JOIN user_reward_balance rb ON u.id = rb.user_id " +
                "ORDER BY rb.points DESC, u.id ASC"
            );
            result.put("usersWithPoints", userWithPoints);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }

    @GetMapping("/quiz-questions")
    public Map<String, Object> getQuizQuestions() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Map<String, Object>> questions = jdbcTemplate.queryForList(
                "SELECT * FROM quiz_questions ORDER BY id LIMIT 10"
            );
            result.put("success", true);
            result.put("data", questions);
            result.put("total", questions.size());
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        return result;
    }
}
