package com.mkam.kursinis.model;

public class Pet {
    public Long id;
    public String name;
    public String species;
    public String speciesLabel;
    public String size;
    public String sizeLabel;
    public String breed;
    public String birthday;

    @Override
    public String toString() {
        return name + " (" + speciesLabel + ")";
    }
}
