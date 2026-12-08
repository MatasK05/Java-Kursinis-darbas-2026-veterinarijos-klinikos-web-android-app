package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.Client;
import com.mkam.kursinis.model.Pet;
import com.mkam.kursinis.model.User;
import java.util.List;

//pet owner manages only own pets
public class PetService {
    private final DataStore store = new DataStore();

    public List<Pet> mine(User user) {
        return Transactions.read(em -> em.createQuery("select p from Pet p where p.owner.id = :id order by p.name", Pet.class)
                .setParameter("id", user.getId())
                .getResultList());
    }

    public Pet find(User user, Long id) {
        Pet pet = store.find(Pet.class, id);
        requireOwner(user, pet);
        return pet;
    }

    public Pet save(User user, Pet pet) {
        if (!(user instanceof Client client)) throw new AccessDeniedException("Gyvūnus registruoja tik savininkai.");
        if (pet.getId() != null) requireOwner(user, store.find(Pet.class, pet.getId()));
        pet.setOwner(client);
        return store.save(pet);
    }

    public void delete(User user, Long id) {
        requireOwner(user, store.find(Pet.class, id));
        Transactions.run(em -> Transactions.block(em, "select count(r) from Reservation r where r.pet.id = :id", id,
                "Gyvūnas turi rezervacijų, todėl jo pašalinti negalima."));
        store.delete(Pet.class, id);
    }

    private void requireOwner(User user, Pet pet) {
        if (!pet.getOwner().getId().equals(user.getId()) && !AccessRules.isAdmin(user))
            throw new AccessDeniedException("Šis gyvūnas jums nepriklauso.");
    }
}
