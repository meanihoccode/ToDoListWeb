package com.example.todolist.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho danh mục công việc
 */
@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 20)
    private String color;

    @Column(length = 10)
    private String icon;

    // Quan hệ nhiều-1 với User
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    // Quan hệ 1-nhiều với Todo
    @OneToMany(mappedBy = "category")
    @JsonIgnore
    private List<Todo> todos = new ArrayList<>();

    public Category(String name, String color, String icon, User user) {
        this.name = name;
        this.color = color;
        this.icon = icon;
        this.user = user;
    }
}

