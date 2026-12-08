package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Client;

public record RegisterRequest(String username, String password, String name, String surname, String email,
                              String phoneNumber, String city, Double latitude, Double longitude) {
    public Client toClient() {
        Client client = new Client();
        client.setUsername(username);
        client.setNewPassword(password);
        client.setName(name);
        client.setSurname(surname);
        client.setEmail(email);
        client.setPhoneNumber(phoneNumber);
        client.setCity(city);
        client.setLatitude(latitude);
        client.setLongitude(longitude);
        return client;
    }
}
