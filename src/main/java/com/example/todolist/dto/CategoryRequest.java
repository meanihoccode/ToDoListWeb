package com.example.todolist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho request tạo/cập nhật Category
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(max = 50, message = "Tên danh mục không được quá 50 ký tự")
    private String name;

    @Size(max = 20, message = "Mã màu không được quá 20 ký tự")
    private String color;

    @Size(max = 10, message = "Icon không được quá 10 ký tự")
    private String icon;
}
