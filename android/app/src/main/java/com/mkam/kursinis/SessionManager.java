package com.mkam.kursinis;

import java.util.Objects;

//one session shared by all screens, it is lost when android closes the app
public final class SessionManager {
    private static final SessionManager INSTANCE = new SessionManager();

    private volatile SessionUser currentUser;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public void setCurrentUser(SessionUser user) {
        currentUser = Objects.requireNonNull(user, "User must not be null");
    }

    public SessionUser getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }
}
