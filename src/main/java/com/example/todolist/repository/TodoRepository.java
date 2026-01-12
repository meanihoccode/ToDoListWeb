package com.example.todolist.repository;

import com.example.todolist.entity.Category;
import com.example.todolist.entity.Priority;
import com.example.todolist.entity.Todo;
import com.example.todolist.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository để thao tác với bảng todos
 */
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Lấy tất cả todo của một user
    List<Todo> findByUserOrderByCreatedAtDesc(User user);

    // Lấy todo theo id và user (để đảm bảo quyền sở hữu)
    Optional<Todo> findByIdAndUser(Long id, User user);

    // Lấy todo chưa hoàn thành của user
    List<Todo> findByUserAndCompletedFalseOrderByCreatedAtDesc(User user);

    // Lấy todo đã hoàn thành của user
    List<Todo> findByUserAndCompletedTrueOrderByCreatedAtDesc(User user);

    // Lấy todo theo category
    List<Todo> findByUserAndCategoryOrderByCreatedAtDesc(User user, Category category);

    // Lấy todo theo priority
    List<Todo> findByUserAndPriorityOrderByCreatedAtDesc(User user, Priority priority);

    // Lấy todo có due date trước một ngày cụ thể
    List<Todo> findByUserAndDueDateBeforeAndCompletedFalseOrderByDueDateAsc(User user, LocalDate date);

    // Lấy todo hôm nay
    List<Todo> findByUserAndDueDateAndCompletedFalseOrderByPriorityDesc(User user, LocalDate date);

    // Lấy todo sắp hết hạn (trong N ngày tới)
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.completed = false AND t.dueDate BETWEEN :startDate AND :endDate ORDER BY t.dueDate ASC")
    List<Todo> findUpcomingTodos(@Param("user") User user, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Lấy todo quá hạn
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.completed = false AND t.dueDate < :today ORDER BY t.dueDate ASC")
    List<Todo> findOverdueTodos(@Param("user") User user, @Param("today") LocalDate today);

    // Tìm kiếm theo title
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY t.createdAt DESC")
    List<Todo> searchByTitle(@Param("user") User user, @Param("keyword") String keyword);

    // Đếm số todo theo trạng thái
    long countByUserAndCompletedFalse(User user);
    long countByUserAndCompletedTrue(User user);

    // ==========================================
    // Statistics Queries
    // ==========================================

    // Đếm tổng số todo của user
    long countByUser(User user);

    // Đếm theo priority
    long countByUserAndPriority(User user, Priority priority);
    long countByUserAndPriorityAndCompletedTrue(User user, Priority priority);

    // Đếm theo category
    long countByUserAndCategory(User user, Category category);
    long countByUserAndCategoryAndCompletedTrue(User user, Category category);

    // Đếm todo quá hạn
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.completed = false AND t.dueDate < :today")
    long countOverdueTodos(@Param("user") User user, @Param("today") LocalDate today);

    // Đếm todo có due date hôm nay
    long countByUserAndDueDate(User user, LocalDate dueDate);
    long countByUserAndDueDateAndCompletedTrue(User user, LocalDate dueDate);

    // Đếm todo được tạo trong khoảng thời gian
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.createdAt >= :startDateTime AND t.createdAt < :endDateTime")
    long countCreatedBetween(@Param("user") User user,
                             @Param("startDateTime") java.time.LocalDateTime startDateTime,
                             @Param("endDateTime") java.time.LocalDateTime endDateTime);

    // Đếm todo hoàn thành trong khoảng thời gian
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.completed = true AND t.updatedAt >= :startDateTime AND t.updatedAt < :endDateTime")
    long countCompletedBetween(@Param("user") User user,
                               @Param("startDateTime") java.time.LocalDateTime startDateTime,
                               @Param("endDateTime") java.time.LocalDateTime endDateTime);

    // Lấy danh sách todo hoàn thành trong khoảng thời gian (để tính streak)
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.completed = true AND t.updatedAt >= :startDateTime ORDER BY t.updatedAt DESC")
    List<Todo> findCompletedAfter(@Param("user") User user, @Param("startDateTime") java.time.LocalDateTime startDateTime);

    // Lấy danh sách todo được tạo hôm nay
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.createdAt >= :startOfDay AND t.createdAt < :endOfDay")
    long countTodayCreated(@Param("user") User user,
                           @Param("startOfDay") java.time.LocalDateTime startOfDay,
                           @Param("endOfDay") java.time.LocalDateTime endOfDay);

    // ==========================================
    // Reminder Queries
    // ==========================================

    // Lấy danh sách todo có reminder đến hạn (chưa gửi thông báo, chưa hoàn thành)
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.completed = false " +
           "AND t.reminderTime IS NOT NULL AND t.reminderTime <= :now " +
           "AND (t.reminderSent IS NULL OR t.reminderSent = false) " +
           "ORDER BY t.reminderTime ASC")
    List<Todo> findDueReminders(@Param("user") User user, @Param("now") java.time.LocalDateTime now);

    // Lấy danh sách todo có reminder trong tương lai
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.completed = false " +
           "AND t.reminderTime IS NOT NULL AND t.reminderTime > :now " +
           "ORDER BY t.reminderTime ASC")
    List<Todo> findUpcomingReminders(@Param("user") User user, @Param("now") java.time.LocalDateTime now);

    // Đếm số reminder đến hạn
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.user = :user AND t.completed = false " +
           "AND t.reminderTime IS NOT NULL AND t.reminderTime <= :now " +
           "AND (t.reminderSent IS NULL OR t.reminderSent = false)")
    long countDueReminders(@Param("user") User user, @Param("now") java.time.LocalDateTime now);
}

