package com.vknair.ios.screens;

import com.vknair.ios.support.Driver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import io.appium.java_client.remote.AppiumWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

/**
 * Base for screen objects. Elements are found by accessibility identifier only, and every
 * lookup waits explicitly for the element it needs.
 */
public abstract class Screen {

    protected final IOSDriver driver = Driver.get();
    protected final WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

    protected static By id(String accessibilityId) {
        return AppiumBy.accessibilityId(accessibilityId);
    }

    protected WebElement element(String accessibilityId) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(id(accessibilityId)));
    }

    protected void tap(String accessibilityId) {
        reveal(accessibilityId);
        wait.until(ExpectedConditions.elementToBeClickable(id(accessibilityId))).click();
    }

    /** Scrolls an element into view if it is in the screen's tree but off-screen (long lists, landscape). */
    protected void reveal(String accessibilityId) {
        WebElement target = element(accessibilityId);
        if (!target.isDisplayed()) {
            driver.executeScript("mobile: scroll",
                    Map.of("elementId", ((AppiumWebElement) target).getId(), "toVisible", true));
        }
    }

    protected void type(String accessibilityId, String text) {
        WebElement field = element(accessibilityId);
        field.click();
        field.clear();
        if (!text.isEmpty()) {
            field.sendKeys(text);
        }
    }

    /** The text an element shows (its accessibility label). */
    protected String label(String accessibilityId) {
        return element(accessibilityId).getAttribute("label");
    }

    /** The accessibility value, used for counts and prices that sit beside a label. */
    protected String value(String accessibilityId) {
        return element(accessibilityId).getAttribute("value");
    }

    protected boolean isShown(String accessibilityId) {
        return !driver.findElements(id(accessibilityId)).isEmpty();
    }

    protected boolean isEnabled(String accessibilityId) {
        return element(accessibilityId).isEnabled();
    }

    /** Parses "$1,234.50" into 1234.50. */
    public static BigDecimal money(String text) {
        return new BigDecimal(text.replace("$", "").replace(",", "").trim());
    }

    public int bagCount() {
        return Integer.parseInt(value("nav.bag"));
    }

    public BagScreen openBag() {
        tap("nav.bag");
        return new BagScreen();
    }
}
