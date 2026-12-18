package com.salla7ly.gui.model;

public class LoginResponse {
    private String token;
    private String role;      // Client / Technician / Admin
    private String fullName;

    public LoginResponse(String token, String role, String fullName) {
        this.token = token; this.role = role; this.fullName = fullName;
    }
    public String getToken() { return token; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
}