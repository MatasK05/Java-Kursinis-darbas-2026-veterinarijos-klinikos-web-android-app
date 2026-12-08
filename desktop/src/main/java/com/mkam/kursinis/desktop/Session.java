package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Company;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AccessRules;

//user who is logged in to the desktop app
public final class Session {
    private static User currentUser;

    private Session() {
    }

    public static User getUser() {
        return currentUser;
    }

    public static void setUser(User user) {
        currentUser = user;
    }

    public static boolean isAdmin() {
        return AccessRules.isAdmin(currentUser);
    }

    //null for admin
    public static Company getCompany() {
        return AccessRules.companyOf(currentUser);
    }
}
