package com.salla7ly.gui.model;

import java.math.BigDecimal;

public class OfferDto {
    private long id;
    private String technicianName;
    private BigDecimal basePrice;
    private String promisedArrivalAt;
    private double technicianRating;
    private String note;

    public OfferDto() {}

    public OfferDto(long id, String technicianName, BigDecimal basePrice,
                    String promisedArrivalAt, double technicianRating, String note) {
        this.id = id;
        this.technicianName = technicianName;
        this.basePrice = basePrice;
        this.promisedArrivalAt = promisedArrivalAt;
        this.technicianRating = technicianRating;
        this.note = note;
    }

    public long getId() { return id; }
    public String getTechnicianName() { return technicianName; }
    public BigDecimal getBasePrice() { return basePrice; }
    public String getPromisedArrivalAt() { return promisedArrivalAt; }
    public double getTechnicianRating() { return technicianRating; }
    public String getNote() { return note; }
}