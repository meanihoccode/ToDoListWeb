package com.example.todolist.repository;

import com.example.todolist.entity.Category;
import com.example.todolist.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository để thao tác với bảng categories
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Lấy tất cả category của một user
    List<Category> findByUserOrderByNameAsc(User user);

    // Lấy category theo id và user
    Optional<Category> findByIdAndUser(Long id, User user);

    // Kiểm tra category tồn tại với tên
    boolean existsByNameAndUser(String name, User user);

    // Đếm số category của user
    long countByUser(User user);
}

