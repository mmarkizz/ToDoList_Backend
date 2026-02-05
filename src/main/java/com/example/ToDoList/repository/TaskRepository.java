package com.example.ToDoList.repository;

import com.example.ToDoList.Entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByStatus(Task.TaskStatus status, Pageable pageable);

    List<Task> findByDueDateBeforeAndStatusNot(
            LocalDateTime dueDate,
            Task.TaskStatus status
    );

    @Query("SELECT t FROM Task t WHERE " +
            "(:title IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
            "(:status IS NULL OR t.status = :status)")
    Page<Task> findByFilters(
            @Param("title") String title,
            @Param("status") Task.TaskStatus status,
            Pageable pageable
    );

    Optional<Task> findByIdAndStatusNot(Long id, Task.TaskStatus status);
}