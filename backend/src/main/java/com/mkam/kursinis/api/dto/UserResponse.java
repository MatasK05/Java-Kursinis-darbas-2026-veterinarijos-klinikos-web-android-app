package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Client;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AccessRules;

public record UserResponse(Long id, String username, String name, String surname, String email, String phoneNumber,
                           String role, String roleLabel, Long companyId, String city) {
    public static UserResponse from(User user) {
        Long companyId = AccessRules.companyOf(user) == null ? null : AccessRules.companyOf(user).getId();
        String city = user instanceof Client client ? client.getCity() : null;
        return new UserResponse(user.getId(), user.getUsername(), user.getName(), user.getSurname(), user.getEmail(),
                user.getPhoneNumber(), user.getRole().name(), user.getRole().toString(), companyId, city);
    }
}
