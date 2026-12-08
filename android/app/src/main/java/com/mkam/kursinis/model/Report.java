package com.mkam.kursinis.model;

import java.util.List;

public class Report {
    public Long id;
    public Long reservationId;
    public String actualStart;
    public String actualEnd;
    public String description;
    public Double walkedKm;
    public boolean fed;
    public boolean walking;
    public List<Long> photoIds;
}
