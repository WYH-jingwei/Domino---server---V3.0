package com.domino.modules.reward;

import com.domino.dto.RewardLedgerRow;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> balance(@RequestParam Long userId) {
        long points = rewardService.getBalance(userId);
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("points", points);
        body.put("badges", List.of());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/grant")
    public ResponseEntity<Map<String, Object>> grant(
            @RequestParam Long userId,
            @RequestParam String eventType,
            @RequestParam String eventId,
            @RequestParam int points) {
        boolean applied = rewardService.grantIfAbsent(userId, eventType, eventId, points);
        Map<String, Object> body = new HashMap<>();
        body.put("applied", applied);
        body.put("balance", rewardService.getBalance(userId));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/ledger")
    public ResponseEntity<Map<String, Object>> ledger(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "50") int limit) {
        List<RewardLedgerRow> rows = rewardService.listLedger(userId, limit);
        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("data", rows);
        body.put("total", rows.size());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<Map<String, Object>> leaderboard(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "20") int limit) {
        List<Map<String, Object>> list = rewardService.getLeaderboard(limit);
        
        Integer userRank = null;
        if (userId != null) {
            userRank = rewardService.getUserRank(userId);
        }
        
        Map<String, Object> body = new HashMap<>();
        body.put("leaderboard", list);
        body.put("userRank", userRank);
        body.put("total", list.size());
        return ResponseEntity.ok(body);
    }
}
