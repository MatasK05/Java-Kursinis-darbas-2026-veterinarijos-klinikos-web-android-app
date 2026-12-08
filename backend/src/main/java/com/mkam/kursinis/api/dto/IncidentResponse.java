package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.Incident;
import java.time.LocalDateTime;

public record IncidentResponse(Long id, String description, String status, String statusLabel, String reportedBy,
                               LocalDateTime created) {
    public static IncidentResponse from(Incident incident) {
        return new IncidentResponse(incident.getId(), incident.getDescription(), incident.getStatus().name(),
                incident.getStatus().toString(), incident.getReportedBy().getFullName(), incident.getDateCreated());
    }
}
