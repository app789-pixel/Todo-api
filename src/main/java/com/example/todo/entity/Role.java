package com.example.todo.entity;

// Enum listing all possible user roles
public enum Role {
    ROLE_USER,      // Standard user: can create, update (not mark done), and delete their own tasks
    ROLE_ADMIN      // Admin: can additionally mark tasks as done and gets a special title prefix
}