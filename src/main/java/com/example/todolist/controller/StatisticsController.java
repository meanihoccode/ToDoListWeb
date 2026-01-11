package com.example.todolist.controller;

import com.example.todolist.dto.MessageResponse;
import com.example.todolist.dto.StatisticsResponse;
import com.example.todolist.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý các API thống kê cho Dashboard
 */
@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * Lấy thống kê tổng quan cho Dashboard
     * GET /api/statistics
     */
    @GetMapping
    public ResponseEntity<?> getStatistics() {
        try {
            StatisticsResponse stats = statisticsService.getStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body(MessageResponse.error("Lỗi khi tải thống kê: " + e.getMessage()));
        }
    }
}

