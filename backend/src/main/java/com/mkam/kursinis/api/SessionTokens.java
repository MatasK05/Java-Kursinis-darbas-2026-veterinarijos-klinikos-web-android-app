package com.mkam.kursinis.api;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AccessRules;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//logged in android users: random token -> user id, kept in server memory
@Component
public class SessionTokens {
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public String create(User user) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, user.getId());
        return token;
    }

    public void remove(String token) {
        if (token != null) tokens.remove(token);
    }

    //user is loaded again on every request, so a new block works at once
    public User currentUser(String token) {
        Long userId = token == null ? null : tokens.get(token);
        if (userId == null) throw new UnauthorizedException("Prisijunkite iš naujo.");
        User user = Transactions.read(em -> em.find(User.class, userId));
        if (user == null) {
            tokens.remove(token);
            throw new UnauthorizedException("Naudotojas nerastas.");
        }
        if (user.isBlocked()) tokens.remove(token);
        AccessRules.requireNotBlocked(user);
        return user;
    }
}
