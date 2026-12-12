package com.vknair.ios.support;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.ScreenOrientation;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * One Appium session for the whole run. Starting a session builds and launches
 * WebDriverAgent, which takes minutes, so tests relaunch the app instead of the session.
 */
public final class Driver {

    private static IOSDriver driver;

    private Driver() {
    }

    public static synchronized IOSDriver get() {
        if (driver == null) {
            driver = start();
        }
        return driver;
    }

    private static IOSDriver start() {
        XCUITestOptions options = new XCUITestOptions()
                .setApp(Settings.require("appPath"))
                .setUdid(Settings.require("udid"))
                .setDeviceName(Settings.get("deviceName", "iPhone"))
                .setNewCommandTimeout(Duration.ofMinutes(5))
                .setWdaLaunchTimeout(Duration.ofMinutes(10))
                .setWdaConnectionTimeout(Duration.ofMinutes(10));
        String version = Settings.get("platformVersion", null);
        if (version != null) {
            options.setPlatformVersion(version);
        }
        // Show the software keyboard, as a real user would see it.
        options.setCapability("appium:connectHardwareKeyboard", false);
        options.setCapability("appium:processArguments", Map.of("args", List.of("-uiTesting")));
        // CI machines can take minutes to finish booting a simulator; the default wait is 2 minutes.
        options.setCapability("appium:simulatorStartupTimeout", Duration.ofMinutes(5).toMillis());

        URI server = URI.create(Settings.get("appiumUrl", "http://127.0.0.1:4723"));
        try {
            return new IOSDriver(server.toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad Appium URL", e);
        } catch (SessionNotCreatedException first) {
            // One retry: the first session on a fresh CI machine can lose a race with the simulator boot.
            System.err.println("Could not start an Appium session, retrying once: " + first.getMessage().lines().findFirst().orElse(""));
            try {
                return new IOSDriver(server.toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Bad Appium URL", e);
            }
        }
    }

    /**
     * Restarts the app with the given launch arguments, so every test starts from a clean state,
     * and waits until the first screen is actually on screen. Very rarely a simulator relaunch
     * leaves the window black, with the UI present but not drawn; one more relaunch clears it.
     */
    public static void relaunch(List<String> launchArguments) {
        IOSDriver d = get();
        if (d.getOrientation() != ScreenOrientation.PORTRAIT) {
            d.rotate(ScreenOrientation.PORTRAIT);
        }
        for (int attempt = 1; ; attempt++) {
            d.terminateApp(Settings.BUNDLE_ID);
            d.executeScript("mobile: launchApp", Map.of("bundleId", Settings.BUNDLE_ID, "arguments", launchArguments));
            if (firstScreenShown(d)) {
                return;
            }
            if (attempt == 2) {
                throw new IllegalStateException("The app's first screen did not appear after two launches");
            }
            System.err.println("First screen not drawn after launch; relaunching once more");
        }
    }

    private static boolean firstScreenShown(IOSDriver d) {
        try {
            new WebDriverWait(d, Duration.ofSeconds(20)).until(drv -> drv.findElements(AppiumBy.iOSNsPredicateString(
                            "name IN {'catalog.search', 'login.submit'} AND visible == true"))
                    .stream().anyMatch(WebElement::isDisplayed));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public static synchronized void quit() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}
