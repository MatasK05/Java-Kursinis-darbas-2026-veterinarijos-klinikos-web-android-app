package com.mkam.kursinis.model;

import jakarta.persistence.*;

@Entity
@Table(name = "managers")
@PrimaryKeyJoinColumn(name = "id", foreignKey = @ForeignKey(name = "fk_managers_base"))
public class Manager extends User {
    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false, foreignKey = @ForeignKey(name = "fk_managers_company"))
    private Company company;

    public Manager() {
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    @Override
    public UserRole getRole() {
        return UserRole.MANAGER;
    }
}
