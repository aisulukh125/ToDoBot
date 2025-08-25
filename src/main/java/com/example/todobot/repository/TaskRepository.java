package com.example.todobot.repository;

import com.example.todobot.model.Task;
import com.example.todobot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByUser(User user);
}
