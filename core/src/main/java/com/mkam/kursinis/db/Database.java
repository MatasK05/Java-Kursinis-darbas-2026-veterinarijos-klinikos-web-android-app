package com.mkam.kursinis.db;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class Database {
    private static EntityManagerFactory factory;

    private Database() {
    }

    //db connect
    public static synchronized void connect() {
        disconnect();
        //load settings
        Path path = Path.of(System.getProperty("kursinis.config", "database.properties"));
        Properties settings = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            settings.load(reader);
        } catch (Exception e) {
            throw new IllegalArgumentException("Nerastas arba neperskaitomas " + path
                    + ". Nukopijuokite database.properties.example į database.properties ir įrašykite ryšio duomenis.", e);
        }
        String host = required(settings, "db.host");
        String port = required(settings, "db.port");
        String name = required(settings, "db.name");
        if (!port.matches("[0-9]{1,5}") || Integer.parseInt(port) < 1 || Integer.parseInt(port) > 65535)
            throw new IllegalArgumentException("db.port turi būti skaičius nuo 1 iki 65535.");
        if (!name.matches("[A-Za-z0-9_]+") || !host.matches("[A-Za-z0-9.:-]+"))
            throw new IllegalArgumentException("Patikrinkite db.host ir db.name reikšmes.");
        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.url", "jdbc:mariadb://" + host + ":" + port + "/" + name
                + "?connectTimeout=5000&socketTimeout=15000");
        properties.put("jakarta.persistence.jdbc.user", required(settings, "db.user"));
        properties.put("jakarta.persistence.jdbc.password", settings.getProperty("db.password", ""));
        try {
            factory = Persistence.createEntityManagerFactory("kursinisPU", properties);
            try (EntityManager em = factory.createEntityManager()) {
                em.createNativeQuery("SELECT 1").getSingleResult();
            }
        } catch (RuntimeException e) {
            disconnect();
            throw e;
        }
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key, "").trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Konfigūracijoje trūksta " + key + ".");
        return value;
    }

    public static synchronized boolean isConnected() {
        return factory != null && factory.isOpen();
    }

    public static synchronized EntityManager getEntityManager() {
        if (!isConnected()) throw new IllegalStateException("Pirmiausia prisijunkite prie duomenų bazės.");
        return factory.createEntityManager();
    }

    //db disconnect
    public static synchronized void disconnect() {
        if (factory != null) {
            if (factory.isOpen()) factory.close();
            factory = null;
        }
    }
}

