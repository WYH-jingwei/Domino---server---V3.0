package com.domino.modules.comment;

import com.domino.entity.CommentEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            @RequestParam String targetType,
            @RequestParam String targetId) {
        List<CommentEntity> data = commentService.list(targetType, targetId);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("data", data);
        return ResponseEntity.ok(body);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @RequestParam Long userId,
            @RequestParam String targetType,
            @RequestParam String targetId,
            @RequestBody Map<String, String> payload) {
        String text = payload.get("body");
        CommentEntity c = commentService.create(userId, targetType, targetId, text);
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("data", c);
        return ResponseEntity.ok(body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable long id, @RequestParam Long userId) {
        boolean ok = commentService.delete(userId, id);
        Map<String, Object> body = new HashMap<>();
        body.put("success", ok);
        return ResponseEntity.ok(body);
    }
}
