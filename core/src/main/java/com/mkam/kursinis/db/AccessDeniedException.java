package com.mkam.kursinis.db;

//user tries to see or change foreign data
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
