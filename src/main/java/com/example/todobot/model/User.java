package com.example.todobot.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telegram_id", nullable = false, unique = true)
    private Long telegramId;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    protected User() {
    }

    public User(Long telegramId) {
        this.telegramId = telegramId;
    }
}
