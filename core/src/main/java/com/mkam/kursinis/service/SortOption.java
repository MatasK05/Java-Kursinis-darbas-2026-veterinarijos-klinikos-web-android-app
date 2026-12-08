package com.mkam.kursinis.service;

public enum SortOption {
    PRICE("Kaina"),
    DISTANCE("Atstumas"),
    RATING("Įvertinimas"),
    POPULARITY("Populiarumas");

    private final String label;

    SortOption(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
