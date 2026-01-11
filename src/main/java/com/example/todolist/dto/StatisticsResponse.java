package com.example.todolist.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

/**
 * DTO chứa thống kê tổng quan cho Dashboard
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponse {

    // Thống kê tổng quan
    private long totalTodos;
    private long completedTodos;
    private long activeTodos;
    private long overdueTodos;
    private double completionRate; // Tỷ lệ hoàn thành (%)

    // Thống kê theo Priority
    private Map<String, Long> todosByPriority;
    private Map<String, Long> completedByPriority;

    // Thống kê theo Category
    private List<CategoryStats> todosByCategory;

    // Thống kê theo thời gian (7 ngày gần nhất)
    private List<DailyStats> dailyStats;

    // Thống kê tuần này
    private WeeklyStats weeklyStats;

    // Thống kê tháng này
    private MonthlyStats monthlyStats;

    // Thống kê hôm nay
    private long todayTotal;
    private long todayCompleted;
    private long todayCreated;

    // Streak - số ngày liên tiếp hoàn thành task
    private int currentStreak;
    private int longestStreak;

    /**
     * Thống kê theo Category
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryStats {
        private Long categoryId;
        private String categoryName;
        private String categoryColor;
        private long totalCount;
        private long completedCount;
        private double completionRate;
    }

    /**
     * Thống kê theo ngày
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyStats {
        private String date; // Format: yyyy-MM-dd
        private String dayOfWeek; // Thứ trong tuần
        private long created;
        private long completed;
    }

    /**
     * Thống kê tuần
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyStats {
        private String weekStart;
        private String weekEnd;
        private long totalCreated;
        private long totalCompleted;
        private double avgPerDay;
    }

    /**
     * Thống kê tháng
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyStats {
        private String month; // Format: yyyy-MM
        private String monthName; // Tên tháng
        private long totalCreated;
        private long totalCompleted;
        private double completionRate;
    }
}

