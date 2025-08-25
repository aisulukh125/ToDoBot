package com.example.todobot.service;

import com.example.todobot.model.Task;
import com.example.todobot.model.User;
import com.example.todobot.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Transactional
    public String addTask(Long telegramId, String text) {
        User user = userService.getUserByTelegramId(telegramId);
        Task task = new Task();
        task.setUser(user);
        task.setText(text);
        taskRepository.save(task);
        return text;
    }

    @Transactional(readOnly = true)
    public String listTasks(Long telegramId) {
        User user = userService.getUserByTelegramId(telegramId);
        if (user == null) return "Вы еще не добавили задачи. Вы можете добавить задачу с помощью команды /add <текст задачи>.";

        List<Task> tasks = taskRepository.findAllByUser(user);
        if (tasks.isEmpty()) return "Вы еще не добавили задачи. Вы можете добавить задачу с помощью команды /add <текст задачи>.";

        return tasks.stream()
                .map(t -> t.getId() + ") [" + (t.getStatus() == Task.Status.DONE ? "✅" : " ") + "] " + t.getText())
                .collect(Collectors.joining("\n"));
    }

    @Transactional
    public String markDone(Long telegramId, Long taskId) {
        User user = userService.getUserByTelegramId(telegramId);
        if (user == null) return "❌ Пользователь не найден.";

        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null || !task.getUser().equals(user)) return "❌ Задача номер %d не найдена.".formatted(taskId);

        task.setStatus(Task.Status.DONE);
        taskRepository.save(task);
        return "✅ Задача номер %d помечена как выполненная".formatted(taskId);
    }

    @Transactional
    public String deleteTask(Long telegramId, Long taskId) {
        User user = userService.getUserByTelegramId(telegramId);
        if (user == null) return "❌ Пользователь не найден.";

        Task task = taskRepository.findById(taskId).orElse(null);
        if (task == null || !task.getUser().equals(user)) return "❌ Задачи номер %d не существует.".formatted(taskId);

        taskRepository.delete(task);
        return "✅ Задача номер %d удалена".formatted(taskId);
    }
}
