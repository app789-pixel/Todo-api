package com.example.todo.exception;

// Thrown during registration when the requested username is already taken
// GlobalExceptionHandler maps this to HTTP 409 Conflict
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}