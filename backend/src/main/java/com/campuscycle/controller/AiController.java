package com.campuscycle.controller;

import com.campuscycle.service.AiDescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiDescriptionService aiDescriptionService;

    @PostMapping("/optimize-description")
    public ResponseEntity<Map<String, String>> optimizeDescription(@RequestBody Map<String, String> request) {
        String category = request.get("category");
        String condition = request.get("condition");
        String basicDesc = request.get("basicDesc");

        log.info("AI优化描述请求: category={}, condition={}, basicDesc={}", category, condition, basicDesc);

        String optimizedDesc = aiDescriptionService.generate(category, condition, basicDesc);

        log.info("AI优化描述结果: {}", optimizedDesc);

        Map<String, String> response = new HashMap<>();
        response.put("optimizedDesc", optimizedDesc);

        return ResponseEntity.ok(response);
    }
}