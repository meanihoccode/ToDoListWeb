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
}

