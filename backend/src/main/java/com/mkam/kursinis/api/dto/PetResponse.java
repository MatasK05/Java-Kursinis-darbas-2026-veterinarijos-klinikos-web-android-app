package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Pet;
import java.time.LocalDate;

public record PetResponse(Long id, String name, String species, String speciesLabel, String size, String sizeLabel,
                          String breed, LocalDate birthday) {
    public static PetResponse from(Pet pet) {
        return new PetResponse(pet.getId(), pet.getName(), pet.getSpecies().name(), pet.getSpecies().toString(),
                pet.getSize().name(), pet.getSize().toString(), pet.getBreed(), pet.getBirthday());
    }
}
