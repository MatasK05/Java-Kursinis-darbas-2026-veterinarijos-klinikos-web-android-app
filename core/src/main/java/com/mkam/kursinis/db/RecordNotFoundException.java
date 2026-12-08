package com.mkam.kursinis.db;

public class RecordNotFoundException extends IllegalArgumentException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
