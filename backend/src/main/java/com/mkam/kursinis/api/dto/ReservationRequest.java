package com.mkam.kursinis.api.dto;

import java.time.LocalDateTime;

public record ReservationRequest(Long petId, Long serviceId, Long employeeId, LocalDateTime start, String notes) {
}
