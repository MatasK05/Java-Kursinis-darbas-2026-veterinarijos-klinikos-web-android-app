package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Reservation;
import java.time.LocalDateTime;

public record ReservationResponse(Long id, Long serviceId, String serviceName, String serviceType, Long companyId,
                                  String companyName, Long petId, String petName, Long clientId, String clientName,
                                  Long employeeId, String employeeName, LocalDateTime start, LocalDateTime end,
                                  String status, String statusLabel, String notes, long unread) {
    public static ReservationResponse from(Reservation r, long unread) {
        return new ReservationResponse(r.getId(), r.getService().getId(), r.getService().getName(),
                r.getService().getType().name(), r.getService().getCompany().getId(), r.getService().getCompany().getName(),
                r.getPet().getId(), r.getPet().getName(), r.getClient().getId(), r.getClient().getFullName(),
                r.getEmployee().getId(), r.getEmployee().getFullName(), r.getStartTime(), r.getEndTime(),
                r.getStatus().name(), r.getStatus().toString(), r.getNotes(), unread);
    }
}
