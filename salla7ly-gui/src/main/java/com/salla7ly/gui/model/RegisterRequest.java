// model/RegisterRequest.java
package com.salla7ly.gui.model;


public class RegisterRequest {
    public String fullName, email, phone, password;

    public RegisterRequest(String fullName, String email, String phone, String password) {
        this.fullName = fullName; this.email = email;
        this.phone = phone; this.password = password;
    }
}
