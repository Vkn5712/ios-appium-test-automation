package com.vknair.ios.screens;

import java.math.BigDecimal;

public class CheckoutScreen extends Screen {

    public CheckoutScreen() {
        element("checkout.name");
    }

    public CheckoutScreen fill(String name, String email, String postalCode) {
        type("checkout.name", name);
        type("checkout.email", email);
        type("checkout.postalCode", postalCode);
        return this;
    }

    public BigDecimal total() {
        return money(label("checkout.total"));
    }

    public ConfirmationScreen placeOrder() {
        tap("checkout.placeOrder");
        return new ConfirmationScreen();
    }

    /** Taps Place Order expecting a validation error, and returns it. */
    public String placeOrderExpectingError() {
        tap("checkout.placeOrder");
        return label("checkout.error");
    }
}
