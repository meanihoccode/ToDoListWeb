package com.example.todolist.controller;

import com.example.todolist.dto.MessageResponse;
import com.example.todolist.dto.TodoRequest;
import com.example.todolist.dto.TodoResponse;
import com.example.todolist.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controller xử lý các API cho Todo
 * Tất cả các API đều yêu cầu xác thực JWT
 */
@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {

    @Autowired
    private TodoService todoService;

    /**
     * Lấy danh sách tất cả todos của user
     * GET /api/todos
     * Query params: filter (all, active, completed, today, overdue, upcoming)
     *              categoryId, priority, search
     */
    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos(
            @RequestParam(defaultValue = "all") String filter,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String search) {

        List<TodoResponse> todos;

        // Tìm kiếm theo từ khóa
        if (search != null && !search.trim().isEmpty()) {
            todos = todoService.searchTodos(search.trim());
            return ResponseEntity.ok(todos);
        }

        // Lọc theo category
        if (categoryId != null) {
            todos = todoService.getTodosByCategory(categoryId);
            return ResponseEntity.ok(todos);
        }

        // Lọc theo priority
        if (priority != null && !priority.isEmpty()) {
            todos = todoService.getTodosByPriority(priority);
            return ResponseEntity.ok(todos);
        }

        // Lọc theo filter
        switch (filter.toLowerCase()) {
            case "active":
                todos = todoService.getActiveTodos();
                break;
            case "completed":
                todos = todoService.getCompletedTodos();
                break;
            case "today":
                todos = todoService.getTodayTodos();
                break;
            case "overdue":
                todos = todoService.getOverdueTodos();
                break;
            case "upcoming":
                todos = todoService.getUpcomingTodos();
                break;
            default:
                todos = todoService.getAllTodos();
        }

        return ResponseEntity.ok(todos);
    }

    /**
     * Tạo todo mới
     * POST /api/todos
     */
    @PostMapping
    public ResponseEntity<?> createTodo(@Valid @RequestBody TodoRequest request) {
        try {
            TodoResponse response = todoService.createTodo(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(MessageResponse.error(e.getMessage()));
        }
    }

    /**
     * Cập nhật todo
     * PUT /api/todos/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request) {
        try {
            TodoResponse response = todoService.updateTodo(id, request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }

    /**
     * Đánh dấu todo hoàn thành/chưa hoàn thành
     * PATCH /api/todos/{id}/complete
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<?> toggleComplete(@PathVariable Long id) {
        try {
            TodoResponse response = todoService.toggleComplete(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }

    /**
     * Xóa todo
     * DELETE /api/todos/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
        try {
            todoService.deleteTodo(id);
            return ResponseEntity.ok(MessageResponse.success("Xóa todo thành công!"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }

    // ==========================================
    // Reminder APIs
    // ==========================================

    /**
     * Lấy danh sách reminders đến hạn
     * GET /api/todos/reminders/due
     */
    @GetMapping("/reminders/due")
    public ResponseEntity<List<TodoResponse>> getDueReminders() {
        List<TodoResponse> reminders = todoService.getDueReminders();
        return ResponseEntity.ok(reminders);
    }

    /**
     * Đánh dấu reminder đã được gửi/xem
     * PATCH /api/todos/{id}/reminder/sent
     */
    @PatchMapping("/{id}/reminder/sent")
    public ResponseEntity<?> markReminderSent(@PathVariable Long id) {
        try {
            TodoResponse response = todoService.markReminderSent(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }

    /**
     * Snooze reminder - nhắc lại sau X phút
     * PATCH /api/todos/{id}/reminder/snooze?minutes=10
     */
    @PatchMapping("/{id}/reminder/snooze")
    public ResponseEntity<?> snoozeReminder(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int minutes) {
        try {
            TodoResponse response = todoService.snoozeReminder(id, minutes);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }

    /**
     * Xóa reminder khỏi todo
     * DELETE /api/todos/{id}/reminder
     */
    @DeleteMapping("/{id}/reminder")
    public ResponseEntity<?> clearReminder(@PathVariable Long id) {
        try {
            TodoResponse response = todoService.clearReminder(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(MessageResponse.error(e.getMessage()));
        }
    }
}

