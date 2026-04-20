package com.domino.modules.quiz;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/questions")
    public ResponseEntity<Map<String, Object>> getQuestions(
            @RequestParam(defaultValue = "5") int count,
            @RequestParam(defaultValue = "0") int difficulty) {
        List<Map<String, Object>> questions = quizService.getQuizQuestions(count, difficulty);
        Map<String, Object> body = new HashMap<>();
        body.put("questions", questions);
        body.put("total", questions.size());
        return ResponseEntity.ok(body);
    }

    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitAnswer(@RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        Long questionId = ((Number) request.get("questionId")).longValue();
        String userAnswer = (String) request.get("userAnswer");
        
        Map<String, Object> result = quizService.submitAnswer(userId, questionId, userAnswer);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(@RequestParam Long userId) {
        Map<String, Object> stats = quizService.getUserStats(userId);
        return ResponseEntity.ok(stats);
    }
}
