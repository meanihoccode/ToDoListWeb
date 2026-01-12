package com.example.todolist.service;

import com.example.todolist.dto.CategoryResponse;
import com.example.todolist.dto.TodoRequest;
import com.example.todolist.dto.TodoResponse;
import com.example.todolist.entity.Category;
import com.example.todolist.entity.Priority;
import com.example.todolist.entity.Todo;
import com.example.todolist.entity.User;
import com.example.todolist.repository.TodoRepository;
import com.example.todolist.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service xử lý logic cho Todo
 */
@Service
public class TodoService {

    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Lấy user hiện tại từ Security Context
     */
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userDetailsService.loadUserEntityByUsername(userDetails.getUsername());
    }

    /**
     * Chuyển đổi Category entity sang CategoryResponse DTO
     */
    private CategoryResponse convertCategoryToResponse(Category category) {
        if (category == null) return null;
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getColor(),
            category.getIcon(),
            0
        );
    }

    /**
     * Chuyển đổi Todo entity sang TodoResponse DTO
     */
    private TodoResponse convertToResponse(Todo todo) {
        TodoResponse response = new TodoResponse();
        response.setId(todo.getId());
        response.setTitle(todo.getTitle());
        response.setDescription(todo.getDescription());
        response.setCompleted(todo.getCompleted());
        response.setPriority(todo.getPriority() != null ? todo.getPriority().name() : Priority.MEDIUM.name());
        response.setPriorityDisplay(todo.getPriority() != null ? todo.getPriority().getDisplayName() : Priority.MEDIUM.getDisplayName());
        response.setDueDate(todo.getDueDate());
        response.setOverdue(todo.getDueDate() != null && todo.getDueDate().isBefore(LocalDate.now()) && !todo.getCompleted());
        response.setCategory(convertCategoryToResponse(todo.getCategory()));
        response.setCreatedAt(todo.getCreatedAt());
        response.setUpdatedAt(todo.getUpdatedAt());
        return response;
    }

    /**
     * Lấy tất cả todo của user hiện tại
     */
    public List<TodoResponse> getAllTodos() {
        User currentUser = getCurrentUser();
        return todoRepository.findByUserOrderByCreatedAtDesc(currentUser)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo chưa hoàn thành
     */
    public List<TodoResponse> getActiveTodos() {
        User currentUser = getCurrentUser();
        return todoRepository.findByUserAndCompletedFalseOrderByCreatedAtDesc(currentUser)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo đã hoàn thành
     */
    public List<TodoResponse> getCompletedTodos() {
        User currentUser = getCurrentUser();
        return todoRepository.findByUserAndCompletedTrueOrderByCreatedAtDesc(currentUser)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo theo category
     */
    public List<TodoResponse> getTodosByCategory(Long categoryId) {
        User currentUser = getCurrentUser();
        Category category = categoryService.getCategoryEntityById(categoryId);
        if (category == null) {
            throw new RuntimeException("Danh mục không tồn tại!");
        }
        return todoRepository.findByUserAndCategoryOrderByCreatedAtDesc(currentUser, category)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo theo priority
     */
    public List<TodoResponse> getTodosByPriority(String priorityStr) {
        User currentUser = getCurrentUser();
        Priority priority = Priority.valueOf(priorityStr.toUpperCase());
        return todoRepository.findByUserAndPriorityOrderByCreatedAtDesc(currentUser, priority)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo hôm nay
     */
    public List<TodoResponse> getTodayTodos() {
        User currentUser = getCurrentUser();
        return todoRepository.findByUserAndDueDateAndCompletedFalseOrderByPriorityDesc(currentUser, LocalDate.now())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo quá hạn
     */
    public List<TodoResponse> getOverdueTodos() {
        User currentUser = getCurrentUser();
        return todoRepository.findOverdueTodos(currentUser, LocalDate.now())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy todo sắp hết hạn (7 ngày tới)
     */
    public List<TodoResponse> getUpcomingTodos() {
        User currentUser = getCurrentUser();
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        return todoRepository.findUpcomingTodos(currentUser, today, nextWeek)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Tìm kiếm todo theo title
     */
    public List<TodoResponse> searchTodos(String keyword) {
        User currentUser = getCurrentUser();
        return todoRepository.searchByTitle(currentUser, keyword)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Tạo todo mới
     */
    public TodoResponse createTodo(TodoRequest request) {
        User currentUser = getCurrentUser();

        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(false);
        todo.setUser(currentUser);

        // Set priority
        if (request.getPriority() != null) {
            try {
                todo.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
            } catch (IllegalArgumentException e) {
                todo.setPriority(Priority.MEDIUM);
            }
        } else {
            todo.setPriority(Priority.MEDIUM);
        }

        // Set due date
        todo.setDueDate(request.getDueDate());

        // Set reminder
        if (request.getReminderTime() != null) {
            todo.setReminderTime(request.getReminderTime());
            todo.setReminderSent(false);
        }

        // Set category
        if (request.getCategoryId() != null) {
            Category category = categoryService.getCategoryEntityById(request.getCategoryId());
            todo.setCategory(category);
        }

        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }

    /**
     * Cập nhật todo
     */
    public TodoResponse updateTodo(Long id, TodoRequest request) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }
        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            try {
                todo.setPriority(Priority.valueOf(request.getPriority().toUpperCase()));
            } catch (IllegalArgumentException e) {
                // Keep existing priority
            }
        }
        if (request.getDueDate() != null) {
            todo.setDueDate(request.getDueDate());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryService.getCategoryEntityById(request.getCategoryId());
            todo.setCategory(category);
        }

        // Update reminder - cho phép null để xóa reminder
        todo.setReminderTime(request.getReminderTime());
        if (request.getReminderTime() != null) {
            todo.setReminderSent(false); // Reset trạng thái khi đặt reminder mới
        }

        Todo updatedTodo = todoRepository.save(todo);
        return convertToResponse(updatedTodo);
    }

    /**
     * Đánh dấu todo hoàn thành/chưa hoàn thành
     */
    public TodoResponse toggleComplete(Long id) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        todo.setCompleted(!todo.getCompleted());
        Todo updatedTodo = todoRepository.save(todo);
        return convertToResponse(updatedTodo);
    }

    /**
     * Xóa todo
     */
    public void deleteTodo(Long id) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        todoRepository.delete(todo);
    }

    /**
     * Lấy danh sách todo có reminder đến hạn (chưa được gửi thông báo)
     */
    public List<TodoResponse> getDueReminders() {
        User currentUser = getCurrentUser();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        return todoRepository.findDueReminders(currentUser, now)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Đánh dấu reminder đã được gửi
     */
    public TodoResponse markReminderSent(Long id) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        todo.setReminderSent(true);
        Todo updatedTodo = todoRepository.save(todo);
        return convertToResponse(updatedTodo);
    }

    /**
     * Snooze reminder - đặt lại thời gian nhắc nhở sau X phút
     */
    public TodoResponse snoozeReminder(Long id, int minutes) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        todo.setReminderTime(java.time.LocalDateTime.now().plusMinutes(minutes));
        todo.setReminderSent(false);
        Todo updatedTodo = todoRepository.save(todo);
        return convertToResponse(updatedTodo);
    }

    /**
     * Xóa reminder khỏi todo
     */
    public TodoResponse clearReminder(Long id) {
        User currentUser = getCurrentUser();

        Todo todo = todoRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Todo không tồn tại hoặc bạn không có quyền!"));

        todo.setReminderTime(null);
        todo.setReminderSent(false);
        Todo updatedTodo = todoRepository.save(todo);
        return convertToResponse(updatedTodo);
    }
}

