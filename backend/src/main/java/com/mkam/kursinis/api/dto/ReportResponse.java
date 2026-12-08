package com.mkam.kursinis.api.dto;

import com.mkam.kursinis.model.ReportPhoto;
import com.mkam.kursinis.model.ServiceReport;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record ReportResponse(Long id, Long reservationId, LocalDateTime actualStart, LocalDateTime actualEnd,
                             String description, BigDecimal walkedKm, boolean fed, boolean walking, List<Long> photoIds) {
    public static ReportResponse from(ServiceReport report, List<ReportPhoto> photos) {
        List<Long> ids = new ArrayList<>();
        for (ReportPhoto photo : photos) ids.add(photo.getId());
        boolean walking = report.getReservation().getService().getType() == com.mkam.kursinis.model.ServiceType.WALKING;
        return new ReportResponse(report.getId(), report.getReservation().getId(), report.getActualStart(),
                report.getActualEnd(), report.getDescription(), report.getWalkedKm(), report.isFed(), walking, ids);
    }
}
