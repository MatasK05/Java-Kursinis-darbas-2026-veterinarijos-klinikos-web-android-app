package com.mkam.kursinis.model;

public enum TimeOffType {
    VACATION("Atostogos"),
    UNAVAILABLE("Paslaugos neteikiamos");

    private final String label;

    TimeOffType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
