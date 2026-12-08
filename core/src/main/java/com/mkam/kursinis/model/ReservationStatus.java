package com.mkam.kursinis.model;

public enum ReservationStatus {
    PENDING("Laukia patvirtinimo"),
    CONFIRMED("Patvirtinta"),
    IN_PROGRESS("Vykdoma"),
    COMPLETED("Įvykdyta"),
    CANCELLED("Atšaukta"),
    REJECTED("Atmesta");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    //allowed transitions
    public boolean canChangeTo(ReservationStatus next) {
        switch (this) {
            case PENDING:
                return next == CONFIRMED || next == REJECTED || next == CANCELLED;
            case CONFIRMED:
                return next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS:
                return next == COMPLETED;
            default:
                return false;
        }
    }

    //takes a place in the calendar
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED || this == IN_PROGRESS;
    }

    @Override
    public String toString() {
        return label;
    }
}
