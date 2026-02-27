package com.example.todo.exception;

// Thrown when a requested task does not exist in the database
// Extends RuntimeException so it does not need to be declared in method signatures
// GlobalExceptionHandler maps this to HTTP 404 Not Found
public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(String message) {
        super(message);
    }
}
