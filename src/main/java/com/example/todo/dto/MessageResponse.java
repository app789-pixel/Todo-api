package com.example.todo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// Generic wrapper used to return simple text messages (e.g. "User created successfully") in a JSON body
@Data
@AllArgsConstructor
public class MessageResponse {
    private String message;
}