package com.domino.modules.reward;

import com.domino.dto.RewardLedgerRow;
import com.domino.mapper.RewardMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class RewardService {

    private final RewardMapper rewardMapper;

    public RewardService(RewardMapper rewardMapper) {
        this.rewardMapper = rewardMapper;
    }

    public long getBalance(long userId) {
        Long b = rewardMapper.findBalance(userId);
        return b == null ? 0L : b;
    }

    private void ensureBalanceRow(long userId) {
        if (rewardMapper.findBalance(userId) == null) {
            rewardMapper.insertBalance(userId, 0);
        }
    }

    /**
     * 幂等发放：相同 idempotencyKey 仅成功一次。
     */
    @Transactional
    public boolean grantIfAbsent(long userId, String eventType, String eventId, int points) {
        String key = userId + ":" + eventType + ":" + eventId;
        try {
            rewardMapper.insertLedger(key, userId, eventType, points);
        } catch (DataIntegrityViolationException e) {
            return false;
        }
        ensureBalanceRow(userId);
        rewardMapper.addPoints(userId, points);
        return true;
    }

    public List<RewardLedgerRow> listLedger(long userId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 200));
        return rewardMapper.listLedger(userId, safeLimit);
    }

    public List<Map<String, Object>> getLeaderboard(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return rewardMapper.getLeaderboard(safeLimit);
    }

    public Integer getUserRank(Long userId) {
        return rewardMapper.getUserRank(userId);
    }
}
