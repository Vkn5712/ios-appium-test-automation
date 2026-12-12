package com.vknair.ios.screens;

import java.math.BigDecimal;

public class BagScreen extends Screen {

    public BagScreen() {
        element("bag.checkout");
    }

    public boolean isEmpty() {
        return isShown("bag.empty");
    }

    public int quantity(String productId) {
        return Integer.parseInt(label("bag.quantity." + productId));
    }

    public BigDecimal lineTotal(String productId) {
        return money(label("bag.lineTotal." + productId));
    }

    public BigDecimal subtotal() {
        return money(label("bag.subtotal"));
    }

    public BigDecimal tax() {
        return money(label("bag.tax"));
    }

    public BigDecimal total() {
        return money(label("bag.total"));
    }

    public BagScreen increase(String productId) {
        tap("bag.increment." + productId);
        return this;
    }

    public BagScreen decrease(String productId) {
        tap("bag.decrement." + productId);
        return this;
    }

    public BagScreen remove(String productId) {
        tap("bag.remove." + productId);
        return this;
    }

    public boolean canCheckOut() {
        return isEnabled("bag.checkout");
    }

    public CatalogScreen back() {
        driver.navigate().back();
        return new CatalogScreen();
    }

    public CheckoutScreen checkOut() {
        tap("bag.checkout");
        return new CheckoutScreen();
    }
}
