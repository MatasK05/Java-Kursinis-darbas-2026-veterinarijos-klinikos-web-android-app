package com.mkam.kursinis.model;

public enum UserRole {
    OWNER("Gyvūno savininkas"),
    CARETAKER("Prižiūrėtojas"),
    MANAGER("Įmonės vadovas"),
    ADMIN("Administratorius");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
