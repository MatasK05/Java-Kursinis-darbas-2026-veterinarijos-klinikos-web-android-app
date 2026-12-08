package com.mkam.kursinis.model;

import jakarta.persistence.*;

@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "id", foreignKey = @ForeignKey(name = "fk_admins_base"))
public class Admin extends User {
    public Admin() {
    }

    @Override
    public UserRole getRole() {
        return UserRole.ADMIN;
    }
}
