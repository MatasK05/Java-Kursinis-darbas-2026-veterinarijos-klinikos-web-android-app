package com.mkam.kursinis.model;

public enum ServiceType {
    VETERINARY("Veterinarija"),
    GROOMING("Kirpimas ir priežiūra"),
    SITTING("Auklė"),
    WALKING("Vedžiojimas"),
    TRAINING("Dresūra"),
    BOARDING("Gyvūnų viešbutis");

    private final String label;

    ServiceType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
