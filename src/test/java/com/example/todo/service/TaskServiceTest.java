package com.example.todo.service;

import com.example.todo.dto.TaskDTO;
import com.example.todo.dto.TaskMapper;
import com.example.todo.entity.Task;
import com.example.todo.entity.User;
import com.example.todo.exception.TaskNotFoundException;
import com.example.todo.repository.TaskRepository;
import com.example.todo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    private User testUser;
    private Task testTask;
    private TaskDTO testTaskDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("user");
        testUser.setPassword("encoded");

        testTask = new Task();
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setDone(false);
        testTask.setOwner(testUser);

        testTaskDTO = new TaskDTO(null, "Test Task", "Test Description", false, "user");

        SecurityContextHolder.clearContext();
    }

    @Test
    void getTasksForUser_shouldReturnPageOfTaskDTOs() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Task> taskPage = new PageImpl<>(List.of(testTask));
        when(taskRepository.findByOwnerUsername("user", pageable)).thenReturn(taskPage);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDTO);

        Page<TaskDTO> result = taskService.getTasksForUser("user", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Task");
    }

    @Test
    void createTask_shouldPersistAndReturnDTO() {
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(testUser));
        when(taskMapper.toEntity(testTaskDTO)).thenReturn(testTask);
        when(taskRepository.save(testTask)).thenReturn(testTask);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDTO);

        TaskDTO result = taskService.createTask(testTaskDTO, "user");

        assertThat(result).isNotNull();
        verify(taskRepository).save(testTask);
        assertThat(testTask.getOwner()).isEqualTo(testUser);
    }

    @Test
    void updateTask_asAdmin_shouldAllowSettingDoneTrue() {
        setSecurityContext("admin", "ROLE_ADMIN");
        TaskDTO doneDTO = new TaskDTO(1L, "Task", "Desc", true, "admin");
        testTask.setOwner(testUser);
        testUser.setUsername("admin");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(testTask)).thenReturn(testTask);
        when(taskMapper.toDto(testTask)).thenReturn(doneDTO);

        TaskDTO result = taskService.updateTask(1L, doneDTO, "admin");

        assertThat(result.isDone()).isTrue();
    }

    @Test
    void updateTask_asUser_shouldThrowWhenSettingDoneTrue() {
        setSecurityContext("user", "ROLE_USER");
        TaskDTO doneDTO = new TaskDTO(1L, "Task", "Desc", true, "user");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        assertThatThrownBy(() -> taskService.updateTask(1L, doneDTO, "user"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Only administrators can mark a task as done");
    }

    @Test
    void updateTask_whenNotOwner_shouldThrowAccessDenied() {
        setSecurityContext("otherUser", "ROLE_USER");
        TaskDTO dto = new TaskDTO(1L, "Task", "Desc", false, "user");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        assertThatThrownBy(() -> taskService.updateTask(1L, dto, "otherUser"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void deleteTask_whenNotOwner_shouldThrowAccessDenied() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        assertThatThrownBy(() -> taskService.deleteTask(1L, "otherUser"))
                .isInstanceOf(AccessDeniedException.class);

        verify(taskRepository, never()).delete(any());
    }

    @Test
    void deleteTask_whenOwner_shouldDelete() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        taskService.deleteTask(1L, "user");

        verify(taskRepository).delete(testTask);
    }

    @Test
    void updateTask_whenTaskNotFound_shouldThrowTaskNotFoundException() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(99L, testTaskDTO, "user"))
                .isInstanceOf(TaskNotFoundException.class);
    }

    private void setSecurityContext(String username, String role) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}