package com.mkam.kursinis.api.dto;

public record ReviewRequest(int rating, Integer petBehaviourRating, String comment) {
}
