package com.vknair.ios.screens;

import java.math.BigDecimal;

public class ConfirmationScreen extends Screen {

    public ConfirmationScreen() {
        element("confirmation.title");
    }

    public String title() {
        return label("confirmation.title");
    }

    public String orderNumber() {
        return label("confirmation.orderNumber");
    }

    public BigDecimal total() {
        return money(label("confirmation.total"));
    }

    public CatalogScreen continueShopping() {
        tap("confirmation.continue");
        return new CatalogScreen();
    }
}
