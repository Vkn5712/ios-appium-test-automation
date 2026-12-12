package com.vknair.ios.screens;

import java.math.BigDecimal;

public class ProductScreen extends Screen {

    public ProductScreen() {
        element("detail.add");
    }

    public String name() {
        return label("detail.name");
    }

    public BigDecimal price() {
        return money(label("detail.price"));
    }

    public int quantity() {
        return Integer.parseInt(label("detail.quantity"));
    }

    public ProductScreen increase(int times) {
        for (int i = 0; i < times; i++) {
            tap("detail.increment");
        }
        return this;
    }

    public ProductScreen decrease(int times) {
        for (int i = 0; i < times; i++) {
            tap("detail.decrement");
        }
        return this;
    }

    public ProductScreen addToBag() {
        tap("detail.add");
        element("detail.added");
        return this;
    }

    public CatalogScreen back() {
        driver.navigate().back();
        return new CatalogScreen();
    }
}
