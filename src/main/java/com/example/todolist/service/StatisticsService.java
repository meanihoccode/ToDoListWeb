package com.example.todolist.service;

import com.example.todolist.dto.StatisticsResponse;
import com.example.todolist.dto.StatisticsResponse.*;
import com.example.todolist.entity.Category;
import com.example.todolist.entity.Priority;
import com.example.todolist.entity.User;
import com.example.todolist.repository.CategoryRepository;
import com.example.todolist.repository.TodoRepository;
import com.example.todolist.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * Service xử lý logic thống kê cho Dashboard
 */
@Service
public class StatisticsService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    // Sử dụng Locale mặc định để tránh lỗi
    private static final Locale LOCALE = Locale.getDefault();

    /**
     * Lấy user hiện tại từ Security Context
     */
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userDetailsService.loadUserEntityByUsername(userDetails.getUsername());
    }

    /**
     * Lấy toàn bộ thống kê cho Dashboard
     */
    public StatisticsResponse getStatistics() {
        User currentUser = getCurrentUser();
        StatisticsResponse stats = new StatisticsResponse();

        try {
            // Thống kê tổng quan
            setOverviewStats(stats, currentUser);

            // Thống kê theo Priority
            setPriorityStats(stats, currentUser);

            // Thống kê theo Category
            setCategoryStats(stats, currentUser);

            // Thống kê theo ngày (7 ngày gần nhất)
            setDailyStats(stats, currentUser);

            // Thống kê tuần này
            setWeeklyStats(stats, currentUser);

            // Thống kê tháng này
            setMonthlyStats(stats, currentUser);

            // Thống kê hôm nay
            setTodayStats(stats, currentUser);

            // Tính streak
            calculateStreak(stats, currentUser);
        } catch (Exception e) {
            // Log lỗi nhưng vẫn trả về stats với giá trị mặc định
            e.printStackTrace();
        }

        return stats;
    }

    /**
     * Thống kê tổng quan
     */
    private void setOverviewStats(StatisticsResponse stats, User user) {
        long total = todoRepository.countByUser(user);
        long completed = todoRepository.countByUserAndCompletedTrue(user);
        long active = todoRepository.countByUserAndCompletedFalse(user);
        long overdue = todoRepository.countOverdueTodos(user, LocalDate.now());

        stats.setTotalTodos(total);
        stats.setCompletedTodos(completed);
        stats.setActiveTodos(active);
        stats.setOverdueTodos(overdue);
        stats.setCompletionRate(total > 0 ? Math.round((double) completed / total * 100 * 10) / 10.0 : 0);
    }

    /**
     * Thống kê theo Priority
     */
    private void setPriorityStats(StatisticsResponse stats, User user) {
        Map<String, Long> todosByPriority = new LinkedHashMap<>();
        Map<String, Long> completedByPriority = new LinkedHashMap<>();

        for (Priority priority : Priority.values()) {
            long total = todoRepository.countByUserAndPriority(user, priority);
            long completed = todoRepository.countByUserAndPriorityAndCompletedTrue(user, priority);

            todosByPriority.put(priority.name(), total);
            completedByPriority.put(priority.name(), completed);
        }

        stats.setTodosByPriority(todosByPriority);
        stats.setCompletedByPriority(completedByPriority);
    }

    /**
     * Thống kê theo Category
     */
    private void setCategoryStats(StatisticsResponse stats, User user) {
        List<Category> categories = categoryRepository.findByUserOrderByNameAsc(user);
        List<CategoryStats> categoryStatsList = new ArrayList<>();

        for (Category category : categories) {
            long total = todoRepository.countByUserAndCategory(user, category);
            long completed = todoRepository.countByUserAndCategoryAndCompletedTrue(user, category);
            double rate = total > 0 ? Math.round((double) completed / total * 100 * 10) / 10.0 : 0;

            categoryStatsList.add(new CategoryStats(
                category.getId(),
                category.getName(),
                category.getColor(),
                total,
                completed,
                rate
            ));
        }

        // Sắp xếp theo số lượng giảm dần
        categoryStatsList.sort((a, b) -> Long.compare(b.getTotalCount(), a.getTotalCount()));
        stats.setTodosByCategory(categoryStatsList);
    }

    /**
     * Thống kê 7 ngày gần nhất
     */
    private void setDailyStats(StatisticsResponse stats, User user) {
        List<DailyStats> dailyStatsList = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            long created = todoRepository.countCreatedBetween(user, startOfDay, endOfDay);
            long completed = todoRepository.countCompletedBetween(user, startOfDay, endOfDay);

            String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, LOCALE);

            dailyStatsList.add(new DailyStats(
                date.format(dateFormatter),
                dayOfWeek,
                created,
                completed
            ));
        }

        stats.setDailyStats(dailyStatsList);
    }

    /**
     * Thống kê tuần này
     */
    private void setWeeklyStats(StatisticsResponse stats, User user) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        LocalDateTime startDateTime = weekStart.atStartOfDay();
        LocalDateTime endDateTime = weekEnd.plusDays(1).atStartOfDay();

        long created = todoRepository.countCreatedBetween(user, startDateTime, endDateTime);
        long completed = todoRepository.countCompletedBetween(user, startDateTime, endDateTime);

        // Số ngày đã qua trong tuần
        long daysPassed = java.time.temporal.ChronoUnit.DAYS.between(weekStart, today) + 1;
        double avgPerDay = daysPassed > 0 ? Math.round((double) completed / daysPassed * 10) / 10.0 : 0;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        stats.setWeeklyStats(new WeeklyStats(
            weekStart.format(formatter),
            weekEnd.format(formatter),
            created,
            completed,
            avgPerDay
        ));
    }

    /**
     * Thống kê tháng này
     */
    private void setMonthlyStats(StatisticsResponse stats, User user) {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.with(TemporalAdjusters.lastDayOfMonth());

        LocalDateTime startDateTime = monthStart.atStartOfDay();
        LocalDateTime endDateTime = monthEnd.plusDays(1).atStartOfDay();

        long created = todoRepository.countCreatedBetween(user, startDateTime, endDateTime);
        long completed = todoRepository.countCompletedBetween(user, startDateTime, endDateTime);
        double rate = created > 0 ? Math.round((double) completed / created * 100 * 10) / 10.0 : 0;

        String monthName = today.getMonth().getDisplayName(TextStyle.FULL, LOCALE);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        stats.setMonthlyStats(new MonthlyStats(
            today.format(formatter),
            monthName,
            created,
            completed,
            rate
        ));
    }

    /**
     * Thống kê hôm nay
     */
    private void setTodayStats(StatisticsResponse stats, User user) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();

        long todayTotal = todoRepository.countByUserAndDueDate(user, today);
        long todayCompleted = todoRepository.countByUserAndDueDateAndCompletedTrue(user, today);
        long todayCreated = todoRepository.countCreatedBetween(user, startOfDay, endOfDay);

        stats.setTodayTotal(todayTotal);
        stats.setTodayCompleted(todayCompleted);
        stats.setTodayCreated(todayCreated);
    }

    /**
     * Tính streak - số ngày liên tiếp có hoàn thành task
     */
    private void calculateStreak(StatisticsResponse stats, User user) {
        LocalDate today = LocalDate.now();
        int currentStreak = 0;
        int longestStreak = 0;
        int tempStreak = 0;

        // Kiểm tra 365 ngày gần nhất
        for (int i = 0; i < 365; i++) {
            LocalDate date = today.minusDays(i);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

            long completedOnDay = todoRepository.countCompletedBetween(user, startOfDay, endOfDay);

            if (completedOnDay > 0) {
                tempStreak++;
                if (i == 0 || currentStreak > 0) {
                    currentStreak = tempStreak;
                }
                longestStreak = Math.max(longestStreak, tempStreak);
            } else {
                if (i == 0) {
                    // Nếu hôm nay chưa hoàn thành task nào, kiểm tra hôm qua
                    currentStreak = 0;
                } else if (currentStreak == tempStreak) {
                    // Streak bị gián đoạn
                    break;
                }
                tempStreak = 0;
            }
        }

        stats.setCurrentStreak(currentStreak);
        stats.setLongestStreak(longestStreak);
    }
}

