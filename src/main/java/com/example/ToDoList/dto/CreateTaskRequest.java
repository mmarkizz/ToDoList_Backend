package com.example.ToDoList.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Запрос на создание задачи")
public class CreateTaskRequest {

    @NotBlank(message = "Название обязательно")
    @Size(min = 3, max = 255)
    @Schema(description = "Название задачи", example = "Закончить проект")
    private String title;

    @Schema(description = "Описание задачи", example = "Реализовать REST API для ToDo листа")
    private String description;

    @Schema(description = "Дедлайн задачи")
    private LocalDateTime dueDate;

    // Конструкторы
    public CreateTaskRequest() {}

    public CreateTaskRequest(String title, String description, LocalDateTime dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
    }

    // Геттеры и сеттеры
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
}