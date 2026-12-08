package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Pet;
import com.mkam.kursinis.model.PetSize;
import com.mkam.kursinis.model.PetSpecies;
import java.time.LocalDate;

public record PetRequest(String name, PetSpecies species, PetSize size, String breed, LocalDate birthday) {
    public void applyTo(Pet pet) {
        pet.setName(name);
        pet.setSpecies(species);
        pet.setSize(size);
        pet.setBreed(breed);
        pet.setBirthday(birthday);
    }
}
