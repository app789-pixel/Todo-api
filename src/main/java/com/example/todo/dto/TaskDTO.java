package com.example.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private boolean done;           // True only if an admin has marked it as completed
    private String ownerUsername;   // Just the username, not the whole User object (avoids circular serialisation)
}