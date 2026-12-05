package com.eurocoin.gymtraker.api;

public class RegisterRequest {

    private final String username;
    private final String password;
    private final String password_confirm;

    public RegisterRequest(String username, String password, String passwordConfirm) {
        this.username = username;
        this.password = password;
        this.password_confirm = passwordConfirm;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getPasswordConfirm() {
        return password_confirm;
    }
}