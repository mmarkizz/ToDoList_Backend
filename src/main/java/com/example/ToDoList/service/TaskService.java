package com.example.ToDoList.service;

import com.example.ToDoList.Entity.Task;
import com.example.ToDoList.dto.CreateTaskRequest;
import com.example.ToDoList.dto.TaskResponse;
import com.example.ToDoList.dto.UpdateTaskRequest;
import com.example.ToDoList.exception.ResourceNotFoundException;
import com.example.ToDoList.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        log.info("Создание новой задачи: {}", request.getTitle());

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(Task.TaskStatus.PENDING)
                .dueDate(request.getDueDate())
                .build();

        Task savedTask = taskRepository.save(task);
        log.info("Задача создана с ID: {}", savedTask.getId());

        return mapToResponse(savedTask);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getAllTasks(String title, Task.TaskStatus status, Pageable pageable) {
        log.debug("Получение задач с фильтрами: title={}, status={}", title, status);
        return taskRepository.findByFilters(title, status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        log.debug("Получение задачи по ID: {}", id);
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Задача с ID " + id + " не найдена"
                ));
        return mapToResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, UpdateTaskRequest request) {
        log.info("Обновление задачи ID: {}", id);

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Задача с ID " + id + " не найдена"
                ));

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        Task updatedTask = taskRepository.save(task);
        log.info("Задача ID {} обновлена", id);

        return mapToResponse(updatedTask);
    }

    @Transactional
    public void deleteTask(Long id) {
        log.info("Удаление задачи ID: {}", id);

        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Задача с ID " + id + " не найдена");
        }

        taskRepository.deleteById(id);
        log.info("Задача ID {} удалена", id);
    }

    @Scheduled(cron = "0 0 9 * * ?") // Каждый день в 9:00
    @Transactional
    public void checkOverdueTasks() {
        log.info("Проверка просроченных задач");
        LocalDateTime now = LocalDateTime.now();

        List<Task> overdueTasks = taskRepository
                .findByDueDateBeforeAndStatusNot(now, Task.TaskStatus.COMPLETED);

        if (!overdueTasks.isEmpty()) {
            log.warn("Найдено {} просроченных задач", overdueTasks.size());
            // Здесь можно добавить логику уведомлений
        }
    }

    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}