package com.domino.modules.comment;

import com.domino.entity.CommentEntity;
import com.domino.mapper.CommentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CommentService {

    private static final int MAX_LEN = 500;
    private static final int MAX_PER_MINUTE = 30;

    private static final Set<String> BLOCKED = Set.of("法轮功", "赌博", "色情");

    private final CommentMapper commentMapper;

    /** 简易频率限制：userId -> 分钟桶 -> 计数 */
    private final ConcurrentHashMap<String, AtomicInteger> rate = new ConcurrentHashMap<>();

    public CommentService(CommentMapper commentMapper) {
        this.commentMapper = commentMapper;
    }

    public List<CommentEntity> list(String targetType, String targetId) {
        return commentMapper.findByTarget(targetType, targetId);
    }

    public CommentEntity create(long userId, String targetType, String targetId, String body) {
        if (body == null || body.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "评论不能为空");
        }
        String t = body.strip();
        if (t.length() > MAX_LEN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "评论过长");
        }
        for (String w : BLOCKED) {
            if (t.toLowerCase(Locale.ROOT).contains(w.toLowerCase(Locale.ROOT))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "内容包含敏感词");
            }
        }
        checkRate(userId);
        CommentEntity c = new CommentEntity();
        c.setUserId(userId);
        c.setTargetType(targetType);
        c.setTargetId(targetId);
        c.setBody(t);
        commentMapper.insert(c);
        return c;
    }

    private void checkRate(long userId) {
        long bucket = System.currentTimeMillis() / 60_000;
        String key = userId + ":" + bucket;
        int n = rate.computeIfAbsent(key, k -> new AtomicInteger()).incrementAndGet();
        if (n > MAX_PER_MINUTE) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "发送过于频繁");
        }
        if (rate.size() > 10_000) {
            rate.clear();
        }
    }

    public boolean delete(long userId, long commentId) {
        return commentMapper.deleteByIdAndUser(commentId, userId) > 0;
    }
}
