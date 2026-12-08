package com.mkam.kursinis.model;

public enum PetSize {
    SMALL("Mažas"),
    MEDIUM("Vidutinis"),
    LARGE("Didelis");

    private final String label;

    PetSize(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
