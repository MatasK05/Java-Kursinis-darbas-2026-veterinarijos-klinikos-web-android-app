package com.mkam.kursinis.model;

public enum IncidentStatus {
    ONGOING("Vykdomas"),
    CLEARED("Išspręstas");

    private final String label;

    IncidentStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
