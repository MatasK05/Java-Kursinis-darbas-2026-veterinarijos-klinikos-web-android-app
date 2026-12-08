package com.mkam.kursinis.api.dto;

import java.math.BigDecimal;

public record ReportRequest(String description, BigDecimal walkedKm, boolean fed) {
}
