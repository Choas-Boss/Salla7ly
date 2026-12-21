package com.salla7ly.gui.model;

import java.math.BigDecimal;

public class OfferDto {
    private long id;
    private long requestId;
    private long technicianId;
    private String technicianName;
    private double averageRating;
    private BigDecimal price;
    private int estimatedHours;
    private String note;
    private String status;
    private String createdAt;

    public OfferDto() {}

    public OfferDto(long id, long requestId, long technicianId, String technicianName,
                    double averageRating, BigDecimal price, int estimatedHours,
                    String note, String status, String createdAt) {
        this.id = id;
        this.requestId = requestId;
        this.technicianId = technicianId;
        this.technicianName = technicianName;
        this.averageRating = averageRating;
        this.price = price;
        this.estimatedHours = estimatedHours;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public long getRequestId() { return requestId; }
    public long getTechnicianId() { return technicianId; }
    public String getTechnicianName() { return technicianName; }
    public double getAverageRating() { return averageRating; }
    public BigDecimal getPrice() { return price; }
    public int getEstimatedHours() { return estimatedHours; }
    public String getNote() { return note; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}