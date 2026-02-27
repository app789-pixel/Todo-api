package com.example.todo.service;

import com.example.todo.dto.TaskDTO;
import com.example.todo.dto.TaskMapper;
import com.example.todo.entity.Task;
import com.example.todo.entity.User;
import com.example.todo.exception.TaskNotFoundException;
import com.example.todo.repository.TaskRepository;
import com.example.todo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

@RequiredArgsConstructor
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;    // MapStruct generated bean for entity <-> DTO conversion


    // Retrieves a paginated list of tasks for the given user
    // @Cacheable: the result is stored in the "tasks" cache keyed by username + page info
    // Subsequent identical calls return the cached result without hitting the DB.
    @Cacheable(value = "tasks", key = "#username + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public Page<TaskDTO> getTasksForUser(String username, Pageable pageable) {
        return taskRepository.findByOwnerUsername(username, pageable)
                .map(taskMapper::toDto);
    }


    // Creates a new task and assigns ownership to the authenticated user
    // @Transactional: the whole method runs in a single DB transaction
    // @CacheEvict(allEntries=true): invalidates all "tasks" cache entries because a new task changes the list.
    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskDTO createTask(TaskDTO taskDTO, String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Convert DTO to entity (id and owner are ignored by the mapper; set owner manually)
        Task task = taskMapper.toEntity(taskDTO);
        task.setOwner(owner);

        // SecurityAspect intercepts this save() call and may prepend "[Internal Use]" if user is admin
        return taskMapper.toDto(taskRepository.save(task));
    }


    // Updates an existing task
    // Enforces: (1) only the owner can modify their task, (2) only admins can mark a task as done
    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public TaskDTO updateTask(Long id, TaskDTO taskDTO, String username) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(String.valueOf(id)));

        // checking if the connexted user is the task owner
        if (!existingTask.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not have permission to modify this task");
        }

        // Only admin can mark a task as done
        if (taskDTO.isDone() && !existingTask.isDone() && !isAdmin()) {
            throw new AccessDeniedException("Only administrators can mark a task as done");
        }
        taskMapper.updateTaskFromDto(taskDTO, existingTask);
        return taskMapper.toDto(taskRepository.save(existingTask));
    }


    // Deletes a task by id after verifying ownership
    @Transactional
    @CacheEvict(value = "tasks", allEntries = true)
    public void deleteTask(Long id, String username) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(String.valueOf(id)));

        // Only the owner is allowed to delete
        if (!existingTask.getOwner().getUsername().equals(username)) {
            throw new AccessDeniedException("You cannot delete this task");
        }
        taskRepository.delete(existingTask);
    }

    // Helper: checks whether the currently authenticated user has ROLE_ADMIN
    // Reads from the SecurityContext
    private boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}