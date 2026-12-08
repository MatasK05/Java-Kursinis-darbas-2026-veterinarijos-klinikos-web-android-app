package com.mkam.kursinis.model;

public enum ServiceLocation {
    AT_PROVIDER("Teikėjo vietoje"),
    AT_CLIENT_HOME("Kliento namuose"),
    OUTDOORS("Lauke");

    private final String label;

    ServiceLocation(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
