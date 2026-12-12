package com.vknair.ios.screens;

public class LoginScreen extends Screen {

    public static final String PASSWORD = "retail-123";

    public LoginScreen() {
        element("login.submit");
    }

    public LoginScreen submit(String username, String password) {
        type("login.username", username);
        type("login.password", password);
        tap("login.submit");
        return this;
    }

    public CatalogScreen signInAs(String username) {
        submit(username, PASSWORD);
        return new CatalogScreen();
    }

    public String error() {
        return label("login.error");
    }

    public boolean isShown() {
        return isShown("login.submit");
    }
}
