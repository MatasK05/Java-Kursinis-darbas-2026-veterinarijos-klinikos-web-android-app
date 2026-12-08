package com.mkam.kursinis.db;

//wrong username or password
public class InvalidLoginException extends AccessDeniedException {
    public InvalidLoginException(String message) {
        super(message);
    }
}
