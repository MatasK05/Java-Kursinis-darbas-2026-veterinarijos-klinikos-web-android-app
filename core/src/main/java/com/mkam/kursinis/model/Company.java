package com.mkam.kursinis.model;

import jakarta.persistence.*;

@Entity
@Table(name = "companies", uniqueConstraints = @UniqueConstraint(name = "uk_company_code", columnNames = "company_code"))
public class Company implements Identifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", length = 120, nullable = false)
    private String name;

    @Column(name = "company_code", length = 30, nullable = false)
    private String companyCode;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "web_site", length = 200)
    private String webSite;

    @Column(name = "phone_number", length = 30)
    private String phoneNumber;

    @ManyToOne
    @JoinColumn(name = "address_id", foreignKey = @ForeignKey(name = "fk_companies_address"))
    private Address address;

    public Company() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWebSite() {
        return webSite;
    }

    public void setWebSite(String webSite) {
        this.webSite = webSite;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getCity() {
        return address == null ? null : address.getCity();
    }

    @Override
    public String toString() {
        return name;
    }
}
