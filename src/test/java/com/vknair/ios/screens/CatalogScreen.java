package com.vknair.ios.screens;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.List;

public class CatalogScreen extends Screen {

    private static final String ROW_PREFIX = "product.row.";

    public CatalogScreen() {
        element("catalog.search");
    }

    /** Ids of the product rows currently in the list, in display order. */
    public List<String> productIds() {
        List<WebElement> rows = driver.findElements(AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeButton' AND name BEGINSWITH '" + ROW_PREFIX + "'"));
        return rows.stream().map(r -> r.getAttribute("name").substring(ROW_PREFIX.length())).toList();
    }

    public String productName(String productId) {
        return label(ROW_PREFIX + productId);
    }

    public BigDecimal productPrice(String productId) {
        return money(value(ROW_PREFIX + productId));
    }

    public CatalogScreen search(String text) {
        type("catalog.search", text + "\n");
        return this;
    }

    /** Taps a segment of the category filter: All, Audio, Home or Accessories. */
    public CatalogScreen filterBy(String category) {
        element("catalog.filter").findElement(id(category)).click();
        return this;
    }

    public boolean showsNoResults() {
        return isShown("catalog.empty");
    }

    public CatalogScreen add(String productId) {
        tap("product.add." + productId);
        return this;
    }

    public ProductScreen open(String productId) {
        tap(ROW_PREFIX + productId);
        return new ProductScreen();
    }

    public LoginScreen signOut() {
        tap("nav.signOut");
        return new LoginScreen();
    }

    public boolean searchFieldShown() {
        return element("catalog.search").isDisplayed();
    }
}
