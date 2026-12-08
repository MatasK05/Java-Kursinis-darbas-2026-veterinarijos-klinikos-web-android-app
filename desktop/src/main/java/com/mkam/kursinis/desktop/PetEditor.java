package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Client;
import com.mkam.kursinis.model.Pet;
import com.mkam.kursinis.model.PetSize;
import com.mkam.kursinis.model.PetSpecies;
import com.mkam.kursinis.service.DataStore;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

public final class PetEditor {
    private PetEditor() {
    }

    public static boolean open(Pet existing, boolean readOnly) {
        DataStore store = new DataStore();
        Pet pet = existing != null ? existing : new Pet();
        FormDialog form = new FormDialog("Gyvūnas", readOnly);
        ComboBox<Client> owner = form.add("Savininkas *", new ComboBox<>());
        owner.getItems().setAll(store.list(Client.class, ""));
        for (Client client : owner.getItems()) {
            if (pet.getOwner() != null && client.getId().equals(pet.getOwner().getId())) owner.setValue(client);
        }
        TextField name = form.add("Vardas *", new TextField(pet.getName()));
        ComboBox<PetSpecies> species = form.add("Rūšis *", new ComboBox<>());
        species.getItems().setAll(PetSpecies.values());
        species.setValue(pet.getSpecies());
        ComboBox<PetSize> size = form.add("Dydis *", new ComboBox<>());
        size.getItems().setAll(PetSize.values());
        size.setValue(pet.getSize());
        TextField breed = form.add("Veislė", new TextField(pet.getBreed()));
        DatePicker birthday = form.add("Gimimo data", Ui.datePicker(pet.getBirthday()));

        return form.show(() -> {
            pet.setOwner(owner.getValue());
            pet.setName(name.getText());
            pet.setSpecies(species.getValue());
            pet.setSize(size.getValue());
            pet.setBreed(breed.getText());
            pet.setBirthday(Ui.date(birthday, "Gimimo data", false));
            store.save(pet);
        });
    }
}
