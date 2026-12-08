package com.mkam.kursinis.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_reports", uniqueConstraints = @UniqueConstraint(name = "uk_report_reservation", columnNames = "reservation_id"))
public class ServiceReport implements Identifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reports_reservation"))
    private Reservation reservation;

    @Column(name = "actual_start")
    private LocalDateTime actualStart;

    @Column(name = "actual_end")
    private LocalDateTime actualEnd;

    @Column(name = "description", length = 4000)
    private String description;

    @Column(name = "walked_km", precision = 6, scale = 2)
    private BigDecimal walkedKm;

    @Column(name = "is_fed", nullable = false)
    private boolean fed;

    public ServiceReport() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public LocalDateTime getActualStart() {
        return actualStart;
    }

    public void setActualStart(LocalDateTime actualStart) {
        this.actualStart = actualStart;
    }

    public LocalDateTime getActualEnd() {
        return actualEnd;
    }

    public void setActualEnd(LocalDateTime actualEnd) {
        this.actualEnd = actualEnd;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getWalkedKm() {
        return walkedKm;
    }

    public void setWalkedKm(BigDecimal walkedKm) {
        this.walkedKm = walkedKm;
    }

    public boolean isFed() {
        return fed;
    }

    public void setFed(boolean fed) {
        this.fed = fed;
    }

    @Override
    public String toString() {
        return "Ataskaita " + reservation;
    }
}
