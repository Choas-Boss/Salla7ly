// model/RequestDto.java
package com.salla7ly.gui.model;

public class RequestDto {
    public int id;
    public String title, category, status;
    public boolean isEmergency;

    public RequestDto(int id, String title, String category, String status, boolean isEmergency) {
        this.id = id; this.title = title; this.category = category;
        this.status = status; this.isEmergency = isEmergency;
    }
}