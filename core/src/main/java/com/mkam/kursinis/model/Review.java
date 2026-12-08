package com.mkam.kursinis.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(name = "uk_review_author", columnNames = {"reservation_id", "author_id"}))
public class Review implements Identifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reviews_reservation"))
    private Reservation reservation;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reviews_author"))
    private User author;

    @Column(name = "rating", nullable = false)
    private int rating;

    //only when caretaker rates the pet
    @Column(name = "pet_behaviour_rating")
    private Integer petBehaviourRating;

    @Column(name = "review_comment", length = 2000)
    private String comment;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "date_created", nullable = false)
    private LocalDateTime dateCreated;

    public Review() {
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

    public User getAuthor() {
        return author;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public Integer getPetBehaviourRating() {
        return petBehaviourRating;
    }

    public void setPetBehaviourRating(Integer petBehaviourRating) {
        this.petBehaviourRating = petBehaviourRating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(LocalDateTime dateCreated) {
        this.dateCreated = dateCreated;
    }

    @PrePersist
    protected void beforeInsert() {
        dateCreated = LocalDateTime.now();
    }

    //owner reviews the provider, caretaker reviews the client
    public boolean isAboutProvider() {
        return author.getId().equals(reservation.getClient().getId());
    }

    @Override
    public String toString() {
        return rating + "/5 " + author.getFullName();
    }
}
