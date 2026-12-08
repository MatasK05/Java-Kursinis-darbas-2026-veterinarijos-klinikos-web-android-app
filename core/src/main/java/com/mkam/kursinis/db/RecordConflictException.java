package com.mkam.kursinis.db;

public class RecordConflictException extends IllegalArgumentException {
    public RecordConflictException(String message) {
        super(message);
    }
}
