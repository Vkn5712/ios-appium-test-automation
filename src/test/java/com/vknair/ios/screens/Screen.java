package com.vknair.ios.screens;

import com.vknair.ios.support.Driver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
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

    /**
     * Scrolls an element into view if it is in the screen's tree but off-screen (long lists, landscape),
     * by dragging the content up as a user would. ("mobile: scroll" with toVisible can't find the
     * scroll view inside a SwiftUI List.)
     */
    protected void reveal(String accessibilityId) {
        for (int drags = 0; drags < 6 && !onScreen(accessibilityId); drags++) {
            Dimension size = driver.manage().window().getSize();
            int x = size.getWidth() / 3;
            driver.executeScript("mobile: dragFromToForDuration", Map.of(
                    "fromX", x, "fromY", (int) (size.getHeight() * 0.75),
                    "toX", x, "toY", (int) (size.getHeight() * 0.35),
                    "duration", 0.4));
        }
    }

    /** True when the element exists and is visible. Lists only create rows near the screen, so it may not exist yet. */
    private boolean onScreen(String accessibilityId) {
        List<WebElement> found = driver.findElements(id(accessibilityId));
        return !found.isEmpty() && found.get(0).isDisplayed();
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
        reveal(accessibilityId);
        return element(accessibilityId).getAttribute("label");
    }

    /** The accessibility value, used for counts and prices that sit beside a label. */
    protected String value(String accessibilityId) {
        reveal(accessibilityId);
        return element(accessibilityId).getAttribute("value");
    }

    protected boolean isShown(String accessibilityId) {
        return !driver.findElements(id(accessibilityId)).isEmpty();
    }

    protected boolean isEnabled(String accessibilityId) {
        reveal(accessibilityId);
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
