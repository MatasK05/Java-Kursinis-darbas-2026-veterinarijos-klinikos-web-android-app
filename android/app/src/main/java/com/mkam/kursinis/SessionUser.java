package com.mkam.kursinis;

import com.mkam.kursinis.model.User;

//token and user from the login answer, the password is never kept
public final class SessionUser {
    private final String token;
    private final User user;

    public SessionUser(String token, User user) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token must not be empty");
        }
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }

    public boolean isOwner() {
        return "OWNER".equals(user.role);
    }

    public boolean isCaretaker() {
        return "CARETAKER".equals(user.role);
    }
}
