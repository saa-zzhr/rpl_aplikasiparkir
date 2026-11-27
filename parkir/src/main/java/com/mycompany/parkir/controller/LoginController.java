package com.mycompany.parkir.controller;

// CONTROLLER: logika login (satu akun tetap)
public class LoginController {

    private static final String USERNAME = "salsa";
    private static final String PASSWORD = "salsa123";

    public boolean login(String username, String password) {
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }
}
