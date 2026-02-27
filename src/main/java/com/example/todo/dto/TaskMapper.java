package com.example.todo.dto;

import com.example.todo.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

// MapStruct mapper: It handles conversions between the Task entity and TaskDTO.
@Mapper(componentModel = "spring")
public interface TaskMapper {

    // Entity -> DTO
    // Maps the nested owner.username field to the flat ownerUsername field in TaskDTO
    @Mapping(source = "owner.username", target = "ownerUsername")
    TaskDTO toDto(Task task);


    // DTO -> Entity
    // "owner" is ignored because it is set explicitly in TaskService after looking up the User
    // "id" is ignored so the DB auto-generates it
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "id", ignore = true)
    Task toEntity(TaskDTO dto);


    // Partial update: copies fields from dto into an already-managed JPA entity (used on PUT /tasks/{id})
    // Ignores owner and id must not be overwritten by the incoming DTO
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateTaskFromDto(TaskDTO dto, @MappingTarget Task task);
}