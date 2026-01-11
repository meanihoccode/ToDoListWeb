package com.example.todolist.service;

import com.example.todolist.dto.CategoryRequest;
import com.example.todolist.dto.CategoryResponse;
import com.example.todolist.entity.Category;
import com.example.todolist.entity.User;
import com.example.todolist.repository.CategoryRepository;
import com.example.todolist.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service xử lý logic cho Category
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CustomUserDetailsService userDetailsService;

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
    private CategoryResponse convertToResponse(Category category) {
        int todoCount = category.getTodos() != null ? category.getTodos().size() : 0;
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getColor(),
            category.getIcon(),
            todoCount
        );
    }

    /**
     * Lấy tất cả category của user hiện tại
     */
    public List<CategoryResponse> getAllCategories() {
        User currentUser = getCurrentUser();
        return categoryRepository.findByUserOrderByNameAsc(currentUser)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Lấy category theo ID
     */
    public CategoryResponse getCategoryById(Long id) {
        User currentUser = getCurrentUser();
        Category category = categoryRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại hoặc bạn không có quyền!"));
        return convertToResponse(category);
    }

    /**
     * Tạo category mới
     */
    public CategoryResponse createCategory(CategoryRequest request) {
        User currentUser = getCurrentUser();

        // Kiểm tra trùng tên
        if (categoryRepository.existsByNameAndUser(request.getName(), currentUser)) {
            throw new RuntimeException("Danh mục với tên này đã tồn tại!");
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setColor(request.getColor() != null ? request.getColor() : "#6366f1");
        category.setIcon(request.getIcon() != null ? request.getIcon() : "📁");
        category.setUser(currentUser);

        Category savedCategory = categoryRepository.save(category);
        return convertToResponse(savedCategory);
    }

    /**
     * Cập nhật category
     */
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        User currentUser = getCurrentUser();

        Category category = categoryRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại hoặc bạn không có quyền!"));

        if (request.getName() != null) {
            category.setName(request.getName());
        }
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }

        Category updatedCategory = categoryRepository.save(category);
        return convertToResponse(updatedCategory);
    }

    /**
     * Xóa category
     */
    public void deleteCategory(Long id) {
        User currentUser = getCurrentUser();

        Category category = categoryRepository.findByIdAndUser(id, currentUser)
                .orElseThrow(() -> new RuntimeException("Danh mục không tồn tại hoặc bạn không có quyền!"));

        categoryRepository.delete(category);
    }

    /**
     * Lấy entity Category theo ID (dùng nội bộ)
     */
    public Category getCategoryEntityById(Long id) {
        User currentUser = getCurrentUser();
        return categoryRepository.findByIdAndUser(id, currentUser).orElse(null);
    }
}

