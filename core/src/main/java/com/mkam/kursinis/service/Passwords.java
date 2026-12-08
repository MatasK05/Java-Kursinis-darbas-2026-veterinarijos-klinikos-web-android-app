package com.mkam.kursinis.service;

import org.mindrot.jbcrypt.BCrypt;

public final class Passwords {
    private Passwords() {
    }

    //bcrypt hash with random salt
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean matches(String password, String hash) {
        if (password == null || hash == null || !hash.startsWith("$2")) return false;
        return BCrypt.checkpw(password, hash);
    }
}
