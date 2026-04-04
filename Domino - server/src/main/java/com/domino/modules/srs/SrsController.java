package com.domino.modules.srs;

import com.domino.entity.SrsItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/srs")
public class SrsController {

    private final SrsService srsService;

    public SrsController(SrsService srsService) {
        this.srsService = srsService;
    }

    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> today(@RequestParam Long userId) {
        List<SrsItem> items = srsService.todayDue(userId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("data", items);
        body.put("total", items.size());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/review")
    public ResponseEntity<Map<String, Object>> review(
            @RequestParam Long userId,
            @RequestParam String word,
            @RequestParam(defaultValue = "true") boolean correct) {
        srsService.recordReview(userId, word, correct);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        return ResponseEntity.ok(body);
    }
}
