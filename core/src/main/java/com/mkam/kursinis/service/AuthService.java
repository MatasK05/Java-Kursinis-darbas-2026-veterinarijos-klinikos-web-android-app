package com.mkam.kursinis.service;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.InvalidLoginException;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.Client;
import com.mkam.kursinis.model.User;
import java.util.List;

public class AuthService {
    private final DataStore store = new DataStore();

    //check username and password
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new IllegalArgumentException("Įveskite prisijungimo vardą ir slaptažodį.");
        List<User> found = Transactions.read(em -> em.createQuery(
                        "select u from User u where u.username = :username", User.class)
                .setParameter("username", username.trim())
                .getResultList());
        //same message, so it does not reveal which part was wrong
        if (found.isEmpty() || !Passwords.matches(password, found.get(0).getPasswordHash()))
            throw new InvalidLoginException("Neteisingas prisijungimo vardas arba slaptažodis.");
        User user = found.get(0);
        if (user.isBlocked()) throw new AccessDeniedException("Paskyra užblokuota. Kreipkitės į administratorių.");
        return user;
    }

    //new pet owner from the android app
    public Client registerOwner(Client client) {
        client.setId(null);
        client.setBlocked(false);
        return store.save(client);
    }
}
