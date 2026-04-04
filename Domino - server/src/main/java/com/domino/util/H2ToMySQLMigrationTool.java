package com.domino.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true")
public class H2ToMySQLMigrationTool implements CommandLineRunner {

    @Autowired
    @Qualifier("h2DataSource")
    private DataSource h2DataSource;

    @Autowired
    @Qualifier("mysqlDataSource")
    private DataSource mysqlDataSource;

    private final JdbcTemplate h2Template;
    private final JdbcTemplate mysqlTemplate;

    public H2ToMySQLMigrationTool(@Qualifier("h2DataSource") DataSource h2DataSource,
                                   @Qualifier("mysqlDataSource") DataSource mysqlDataSource) {
        this.h2Template = new JdbcTemplate(h2DataSource);
        this.mysqlTemplate = new JdbcTemplate(mysqlDataSource);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("开始H2到MySQL的数据迁移...");

        try {
            migrateUsers();
            migrateQueryHistory();
            migratePhoneticResults();
            migratePhoneticCache();
            migrateUserFavorites();
            migrateLearnedWords();
            migratePronunciationJobs();
            migrateSrsItems();
            migrateUserRewardBalance();
            migrateRewardLedger();
            migrateComments();

            log.info("数据迁移完成！");
        } catch (Exception e) {
            log.error("数据迁移失败", e);
            throw e;
        }
    }

    private void migrateUsers() {
        log.info("迁移用户表...");
        String sql = "SELECT username, email, password, subscription_type, created_time, last_login_time, status, role FROM users";
        List<Map<String, Object>> users = h2Template.queryForList(sql);

        for (Map<String, Object> user : users) {
            String insertSql = "INSERT INTO users (username, email, password, subscription_type, created_time, last_login_time, status, role) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE email = VALUES(email)";

            mysqlTemplate.update(insertSql,
                    user.get("username"),
                    user.get("email"),
                    user.get("password"),
                    user.get("subscription_type"),
                    user.get("created_time"),
                    user.get("last_login_time"),
                    user.get("status"),
                    user.get("role"));
        }
        log.info("用户表迁移完成，共迁移 {} 条记录", users.size());
    }

    private void migrateQueryHistory() {
        log.info("迁移查询历史表...");
        String sql = "SELECT user_id, original_text, cleaned_text, query_count, query_time, status, processing_time FROM query_history";
        List<Map<String, Object>> histories = h2Template.queryForList(sql);

        for (Map<String, Object> history : histories) {
            String insertSql = "INSERT INTO query_history (user_id, original_text, cleaned_text, query_count, query_time, status, processing_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            mysqlTemplate.update(insertSql,
                    history.get("user_id"),
                    history.get("original_text"),
                    history.get("cleaned_text"),
                    history.get("query_count"),
                    history.get("query_time"),
                    history.get("status"),
                    history.get("processing_time"));
        }
        log.info("查询历史表迁移完成，共迁移 {} 条记录", histories.size());
    }

    private void migratePhoneticResults() {
        log.info("迁移音标结果表...");
        String sql = "SELECT query_id, word, uk_phonetic, us_phonetic, audio_url, uk_audio, us_audio, " +
                "en_definition, zh_definition, confidence_score, source, has_error, error_message FROM phonetic_results";
        List<Map<String, Object>> results = h2Template.queryForList(sql);

        for (Map<String, Object> result : results) {
            String insertSql = "INSERT INTO phonetic_results (query_id, word, uk_phonetic, us_phonetic, audio_url, uk_audio, us_audio, " +
                    "en_definition, zh_definition, confidence_score, source, has_error, error_message) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            mysqlTemplate.update(insertSql,
                    result.get("query_id"),
                    result.get("word"),
                    result.get("uk_phonetic"),
                    result.get("us_phonetic"),
                    result.get("audio_url"),
                    result.get("uk_audio"),
                    result.get("us_audio"),
                    result.get("en_definition"),
                    result.get("zh_definition"),
                    result.get("confidence_score"),
                    result.get("source"),
                    result.get("has_error"),
                    result.get("error_message"));
        }
        log.info("音标结果表迁移完成，共迁移 {} 条记录", results.size());
    }

    private void migratePhoneticCache() {
        log.info("迁移音标缓存表...");
        String sql = "SELECT word, uk_phonetic, us_phonetic, audio_url, uk_audio, us_audio, " +
                "en_definition, zh_definition, confidence_score, source, created_at, access_count FROM phonetic_cache";
        List<Map<String, Object>> cache = h2Template.queryForList(sql);

        for (Map<String, Object> item : cache) {
            String insertSql = "INSERT INTO phonetic_cache (word, uk_phonetic, us_phonetic, audio_url, uk_audio, us_audio, " +
                    "en_definition, zh_definition, confidence_score, source, created_at, access_count) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE uk_phonetic = VALUES(uk_phonetic)";

            mysqlTemplate.update(insertSql,
                    item.get("word"),
                    item.get("uk_phonetic"),
                    item.get("us_phonetic"),
                    item.get("audio_url"),
                    item.get("uk_audio"),
                    item.get("us_audio"),
                    item.get("en_definition"),
                    item.get("zh_definition"),
                    item.get("confidence_score"),
                    item.get("source"),
                    item.get("created_at"),
                    item.get("access_count"));
        }
        log.info("音标缓存表迁移完成，共迁移 {} 条记录", cache.size());
    }

    private void migrateUserFavorites() {
        log.info("迁移用户收藏表...");
        String sql = "SELECT user_id, word, phonetic_data, created_time, remark, category FROM user_favorites";
        List<Map<String, Object>> favorites = h2Template.queryForList(sql);

        for (Map<String, Object> favorite : favorites) {
            String insertSql = "INSERT INTO user_favorites (user_id, word, phonetic_data, created_time, remark, category) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE remark = VALUES(remark)";

            mysqlTemplate.update(insertSql,
                    favorite.get("user_id"),
                    favorite.get("word"),
                    favorite.get("phonetic_data"),
                    favorite.get("created_time"),
                    favorite.get("remark"),
                    favorite.get("category"));
        }
        log.info("用户收藏表迁移完成，共迁移 {} 条记录", favorites.size());
    }

    private void migrateLearnedWords() {
        log.info("迁移已学习单词表...");
        String sql = "SELECT user_id, word, learned_time, proficiency_level, review_count, next_review_time FROM learned_words";
        List<Map<String, Object>> learned = h2Template.queryForList(sql);

        for (Map<String, Object> word : learned) {
            String insertSql = "INSERT INTO learned_words (user_id, word, learned_time, proficiency_level, review_count, next_review_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE proficiency_level = VALUES(proficiency_level)";

            mysqlTemplate.update(insertSql,
                    word.get("user_id"),
                    word.get("word"),
                    word.get("learned_time"),
                    word.get("proficiency_level"),
                    word.get("review_count"),
                    word.get("next_review_time"));
        }
        log.info("已学习单词表迁移完成，共迁移 {} 条记录", learned.size());
    }

    private void migratePronunciationJobs() {
        log.info("迁移发音评分任务表...");
        String sql = "SELECT id, user_id, reference_text, status, accuracy, fluency, completeness, error_message, created_at, updated_at FROM pronunciation_jobs";
        List<Map<String, Object>> jobs = h2Template.queryForList(sql);

        for (Map<String, Object> job : jobs) {
            String insertSql = "INSERT INTO pronunciation_jobs (id, user_id, reference_text, status, accuracy, fluency, completeness, error_message, created_at, updated_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE status = VALUES(status)";

            mysqlTemplate.update(insertSql,
                    job.get("id"),
                    job.get("user_id"),
                    job.get("reference_text"),
                    job.get("status"),
                    job.get("accuracy"),
                    job.get("fluency"),
                    job.get("completeness"),
                    job.get("error_message"),
                    job.get("created_at"),
                    job.get("updated_at"));
        }
        log.info("发音评分任务表迁移完成，共迁移 {} 条记录", jobs.size());
    }

    private void migrateSrsItems() {
        log.info("迁移SRS复习项表...");
        String sql = "SELECT user_id, word, interval_index, next_review_date, updated_at FROM srs_items";
        List<Map<String, Object>> items = h2Template.queryForList(sql);

        for (Map<String, Object> item : items) {
            String insertSql = "INSERT INTO srs_items (user_id, word, interval_index, next_review_date, updated_at) " +
                    "VALUES (?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE interval_index = VALUES(interval_index)";

            mysqlTemplate.update(insertSql,
                    item.get("user_id"),
                    item.get("word"),
                    item.get("interval_index"),
                    item.get("next_review_date"),
                    item.get("updated_at"));
        }
        log.info("SRS复习项表迁移完成，共迁移 {} 条记录", items.size());
    }

    private void migrateUserRewardBalance() {
        log.info("迁移用户积分余额表...");
        String sql = "SELECT user_id, points FROM user_reward_balance";
        List<Map<String, Object>> balances = h2Template.queryForList(sql);

        for (Map<String, Object> balance : balances) {
            String insertSql = "INSERT INTO user_reward_balance (user_id, points) " +
                    "VALUES (?, ?) " +
                    "ON DUPLICATE KEY UPDATE points = VALUES(points)";

            mysqlTemplate.update(insertSql,
                    balance.get("user_id"),
                    balance.get("points"));
        }
        log.info("用户积分余额表迁移完成，共迁移 {} 条记录", balances.size());
    }

    private void migrateRewardLedger() {
        log.info("迁移奖励流水表...");
        String sql = "SELECT idempotency_key, user_id, event_type, points, created_at FROM reward_ledger";
        List<Map<String, Object>> ledger = h2Template.queryForList(sql);

        for (Map<String, Object> entry : ledger) {
            String insertSql = "INSERT INTO reward_ledger (idempotency_key, user_id, event_type, points, created_at) " +
                    "VALUES (?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE points = VALUES(points)";

            mysqlTemplate.update(insertSql,
                    entry.get("idempotency_key"),
                    entry.get("user_id"),
                    entry.get("event_type"),
                    entry.get("points"),
                    entry.get("created_at"));
        }
        log.info("奖励流水表迁移完成，共迁移 {} 条记录", ledger.size());
    }

    private void migrateComments() {
        log.info("迁移评论表...");
        String sql = "SELECT user_id, target_type, target_id, body, created_at FROM comments";
        List<Map<String, Object>> comments = h2Template.queryForList(sql);

        for (Map<String, Object> comment : comments) {
            String insertSql = "INSERT INTO comments (user_id, target_type, target_id, body, created_at) " +
                    "VALUES (?, ?, ?, ?, ?)";

            mysqlTemplate.update(insertSql,
                    comment.get("user_id"),
                    comment.get("target_type"),
                    comment.get("target_id"),
                    comment.get("body"),
                    comment.get("created_at"));
        }
        log.info("评论表迁移完成，共迁移 {} 条记录", comments.size());
    }
}