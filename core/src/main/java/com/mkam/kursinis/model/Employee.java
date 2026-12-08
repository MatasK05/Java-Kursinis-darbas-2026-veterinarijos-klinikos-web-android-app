package com.mkam.kursinis.model;

import jakarta.persistence.*;

@Entity
@Table(name = "employees")
@PrimaryKeyJoinColumn(name = "id", foreignKey = @ForeignKey(name = "fk_employees_base"))
public class Employee extends User {
    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false, foreignKey = @ForeignKey(name = "fk_employees_company"))
    private Company company;

    @Column(name = "position_name", length = 80)
    private String position;

    @Column(name = "specialization", length = 120)
    private String specialization;

    public Employee() {
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public UserRole getRole() {
        return UserRole.CARETAKER;
    }
}
