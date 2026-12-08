package com.mkam.kursinis.model;

public enum PetSpecies {
    DOG("Šuo"),
    CAT("Katė"),
    RABBIT("Triušis"),
    BIRD("Paukštis"),
    RODENT("Graužikas"),
    OTHER("Kita");

    private final String label;

    PetSpecies(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
