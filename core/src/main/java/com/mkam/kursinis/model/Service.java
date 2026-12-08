package com.mkam.kursinis.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "services")
public class Service implements Identifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id", nullable = false, foreignKey = @ForeignKey(name = "fk_services_company"))
    private Company company;

    @Column(name = "service_name", length = 120, nullable = false)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", length = 20, nullable = false)
    private ServiceType type;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_location", length = 20, nullable = false)
    private ServiceLocation location;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "is_unavailable", nullable = false)
    private boolean temporarilyUnavailable;

    //which pets are served
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_species", joinColumns = @JoinColumn(name = "service_id"), foreignKey = @ForeignKey(name = "fk_service_species"))
    @Enumerated(EnumType.STRING)
    @Column(name = "species", length = 20, nullable = false)
    private Set<PetSpecies> allowedSpecies = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "service_sizes", joinColumns = @JoinColumn(name = "service_id"), foreignKey = @ForeignKey(name = "fk_service_sizes"))
    @Enumerated(EnumType.STRING)
    @Column(name = "pet_size", length = 20, nullable = false)
    private Set<PetSize> allowedSizes = new HashSet<>();

    //assigned caretakers
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "service_caretakers", joinColumns = @JoinColumn(name = "service_id"), inverseJoinColumns = @JoinColumn(name = "employee_id"))
    private Set<Employee> caretakers = new HashSet<>();

    public Service() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ServiceType getType() {
        return type;
    }

    public void setType(ServiceType type) {
        this.type = type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public ServiceLocation getLocation() {
        return location;
    }

    public void setLocation(ServiceLocation location) {
        this.location = location;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isTemporarilyUnavailable() {
        return temporarilyUnavailable;
    }

    public void setTemporarilyUnavailable(boolean temporarilyUnavailable) {
        this.temporarilyUnavailable = temporarilyUnavailable;
    }

    public Set<PetSpecies> getAllowedSpecies() {
        return allowedSpecies;
    }

    public void setAllowedSpecies(Set<PetSpecies> allowedSpecies) {
        this.allowedSpecies = allowedSpecies;
    }

    public Set<PetSize> getAllowedSizes() {
        return allowedSizes;
    }

    public void setAllowedSizes(Set<PetSize> allowedSizes) {
        this.allowedSizes = allowedSizes;
    }

    public Set<Employee> getCaretakers() {
        return caretakers;
    }

    public void setCaretakers(Set<Employee> caretakers) {
        this.caretakers = caretakers;
    }

    //can be booked now
    public boolean isAvailable() {
        return active && !temporarilyUnavailable;
    }

    @Override
    public String toString() {
        return name + " (" + company + ")";
    }
}
