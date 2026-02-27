package com.example.todo.repository;

import com.example.todo.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    // SELECT * FROM task WHERE owner.username = :username
    // Returns a paginated slice so the endpoint doesn't load all tasks at once
    Page<Task> findByOwnerUsername(String username, Pageable pageable);
}